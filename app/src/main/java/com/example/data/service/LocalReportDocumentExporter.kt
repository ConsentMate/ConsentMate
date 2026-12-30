package com.example.data.service

import com.example.data.repository.ConsentReportLocalization

import android.content.Context
import android.system.Os
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.domain.model.ConsentReport
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionRecordVersion
import com.example.domain.repository.ReportDocumentExporter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Exports ConsentMate reports locally inside app-private `filesDir/exports/`:
 * - PDF via Android PdfDocument (primary evidence-oriented format)
 * - DOCX via genuine OpenXML ZIP packaging (editable convenience format)
 * - XLSX via genuine OpenXML SpreadsheetML ZIP packaging (editable convenience format)
 */
class LocalReportDocumentExporter(
    context: Context
) : ReportDocumentExporter {

    private val prodExportDir = File(context.filesDir, "exports").apply { mkdirs() }
    private val sandboxExportDir = File(context.filesDir, "dev_sandbox_exports").apply { mkdirs() }

    @Volatile
    private var sandboxActive: Boolean = false

    private val activeExportDir: File
        get() = (if (sandboxActive) sandboxExportDir else prodExportDir).also(::ensureSafeExportDirectory)

    override fun setSandboxMode(enabled: Boolean) {
        if (!enabled) {
            ensureSafeExportDirectory(sandboxExportDir)
            sandboxExportDir.listFiles()?.forEach { entry ->
                // File.delete() unlinks a symbolic link; it does not delete its target.
                if (isSymbolicLink(entry) || entry.isFile) entry.delete()
            }
        }
        sandboxActive = enabled
    }

    override fun exportReport(
        format: ReportFormat,
        report: ConsentReport,
        version: SessionRecordVersion,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        deviceKeyMetadata: DeviceKeyMetadata,
        publisherInfo: PublisherAttestationInfo,
        languageCode: String
    ): Result<File> = runCatching {
        val safeBase = report.id.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = resolveConfinedFile("${safeBase}.${format.extension}")
        when (format) {
            ReportFormat.PDF -> writePdf(file, report, languageCode)
            ReportFormat.DOCX -> writeBytesAtomically(file, buildDocxBytes(report, languageCode))
            ReportFormat.XLSX -> writeBytesAtomically(file, buildXlsxBytes(report, version, languageCode))
        }
        file
    }

    override fun getExportedFile(fileName: String): File? {
        val file = resolveConfinedFile(fileName)
        return if (file.exists()) file else null
    }

    override fun deleteExportedFile(fileName: String) {
        val file = resolveConfinedFile(fileName)
        if (file.exists()) file.delete()
    }

    override fun wipeAllExportedFiles() {
        activeExportDir.listFiles()?.forEach { it.delete() }
    }

    override fun inspectExportStorage(): Pair<Int, Long> {
        val files = activeExportDir.listFiles()
            ?.filter { !isSymbolicLink(it) && it.isFile }
            .orEmpty()
        return files.size to files.sumOf { it.length() }
    }

    private fun resolveConfinedFile(fileName: String): File {
        val baseDir = activeExportDir
        require(fileName.matches(Regex("[a-zA-Z0-9][a-zA-Z0-9._-]{0,180}"))) {
            "Invalid export filename"
        }
        require(fileName != "." && fileName != "..") { "Invalid export filename" }
        val candidate = File(baseDir, fileName)
        require(!isSymbolicLink(candidate)) { "Symbolic links are not permitted in export storage" }
        val baseCanonical = baseDir.canonicalPath
        val targetCanonical = candidate.canonicalPath
        require(targetCanonical.startsWith(baseCanonical + File.separator)) {
            "Invalid export path"
        }
        return candidate
    }

    /**
     * Publish a completed export in one same-directory rename. A process crash
     * during document generation therefore cannot leave a partially-written
     * report at the final filename.
     */
    private fun writeBytesAtomically(target: File, bytes: ByteArray) {
        writeOutputAtomically(target) { output -> output.write(bytes) }
    }

    private fun writeOutputAtomically(target: File, write: (FileOutputStream) -> Unit) {
        val directory = target.parentFile
            ?: throw IllegalArgumentException("Export target has no parent directory")
        ensureSafeExportDirectory(directory)
        require(!isSymbolicLink(target)) {
            "Symbolic links are not permitted in export storage"
        }
        val temporary = File.createTempFile(".consentmate-export-", ".tmp", directory)
        try {
            FileOutputStream(temporary).use { output ->
                write(output)
                output.flush()
                output.fd.sync()
            }
            require(!isSymbolicLink(temporary) && !isSymbolicLink(target)) {
                "Symbolic links are not permitted in export storage"
            }
            // Prefer the NIO atomic move where available (JVM/Robolectric and
            // Android API 26+). Android API 24/25 lack java.nio.file, so retain
            // the platform Os.rename fallback for those supported runtimes.
            val nioMoveAvailable = try {
                val filesClass = Class.forName("java.nio.file.Files")
                val pathClass = Class.forName("java.nio.file.Path")
                val copyOptionClass = Class.forName("java.nio.file.CopyOption")
                val standardCopyOption = Class.forName("java.nio.file.StandardCopyOption")
                val atomicMove = standardCopyOption.getField("ATOMIC_MOVE").get(null)
                val replaceExisting = standardCopyOption.getField("REPLACE_EXISTING").get(null)
                val options = java.lang.reflect.Array.newInstance(copyOptionClass, 2).apply {
                    java.lang.reflect.Array.set(this, 0, atomicMove)
                    java.lang.reflect.Array.set(this, 1, replaceExisting)
                }
                try {
                    filesClass.getMethod("move", pathClass, pathClass, options.javaClass)
                        .invoke(null, temporary.toPath(), target.toPath(), options)
                } catch (failure: java.lang.reflect.InvocationTargetException) {
                    throw IllegalStateException("Atomic report publication failed.", failure.targetException)
                } catch (failure: ReflectiveOperationException) {
                    throw IllegalStateException("Atomic report publication is unavailable.", failure)
                }
                true
            } catch (_: ClassNotFoundException) {
                false
            }
            if (!nioMoveAvailable) {
                Os.rename(temporary.absolutePath, target.absolutePath)
            }
            check(target.isFile && target.length() > 0L) {
                "Atomic report publication did not create the destination file"
            }
        } finally {
            if (temporary.exists() || isSymbolicLink(temporary)) temporary.delete()
        }
    }

    private fun ensureSafeExportDirectory(directory: File) {
        require(!isSymbolicLink(directory)) {
            "Symbolic links are not permitted for the export directory"
        }
        if (!directory.exists()) {
            require(directory.mkdirs() || directory.isDirectory) {
                "Unable to create the private export directory"
            }
        }
        require(directory.isDirectory && !isSymbolicLink(directory)) {
            "Export storage must be a real directory"
        }
    }

    /**
     * Keep java.nio.file types out of the verifier path on Android 24/25.
     * Android's lstat fallback also detects dangling symbolic links.
     */
    private fun isSymbolicLink(file: File): Boolean {
        try {
            val path = File::class.java.getMethod("toPath").invoke(file)
            val pathClass = Class.forName("java.nio.file.Path")
            return Class.forName("java.nio.file.Files")
                .getMethod("isSymbolicLink", pathClass)
                .invoke(null, path) as Boolean
        } catch (_: ClassNotFoundException) {
            // Android API 24/25 do not provide java.nio.file.
        } catch (_: NoSuchMethodException) {
            // Older Android runtimes may not expose the NIO bridge.
        } catch (failure: ReflectiveOperationException) {
            throw IllegalStateException("Unable to inspect report export path.", failure)
        }

        try {
            val osClass = Class.forName("android.system.Os")
            val stat = osClass.getMethod("lstat", String::class.java)
                .invoke(null, file.absolutePath)
            val mode = stat.javaClass.getField("st_mode").getInt(stat)
            val constants = Class.forName("android.system.OsConstants")
            return constants.getMethod("S_ISLNK", Int::class.javaPrimitiveType)
                .invoke(null, mode) as Boolean
        } catch (failure: java.lang.reflect.InvocationTargetException) {
            val cause = failure.targetException
            if (cause.javaClass.name == "android.system.ErrnoException") {
                val errno = cause.javaClass.getField("errno").getInt(cause)
                val noEntry = Class.forName("android.system.OsConstants").getField("ENOENT").getInt(null)
                if (errno == noEntry) return false
                throw IllegalStateException("Unable to inspect report export path.", cause)
            }
            throw IllegalStateException("Unable to inspect report export path.", cause)
        } catch (failure: ReflectiveOperationException) {
            throw IllegalStateException("Unable to inspect report export path.", failure)
        }
    }

    private fun writePdf(file: File, report: ConsentReport, languageCode: String) {
        val pdf = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40f
            val maxTextWidth = pageWidth - margin * 2

            val headerPaint = Paint().apply {
                color = Color.rgb(14, 25, 56)
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 18f
                isFakeBoldText = true
            }
            val subtitlePaint = Paint().apply {
                color = Color.rgb(230, 186, 83)
                textSize = 10.5f
            }
            val sectionTitlePaint = Paint().apply {
                color = Color.rgb(30, 64, 175)
                textSize = 12f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(24, 30, 44)
                textSize = 10f
            }
            val footerPaint = Paint().apply {
                color = Color.rgb(100, 110, 128)
                textSize = 8.5f
            }

            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas

            fun makeTextLayout(text: String, paint: Paint, width: Int): StaticLayout =
                StaticLayout.Builder
                    .obtain(text, 0, text.length, TextPaint(paint), width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setIncludePad(false)
                    .build()

            fun drawShapedTextAt(text: String, paint: Paint, x: Float, top: Float, width: Int): Int {
                val layout = makeTextLayout(text, paint, width)
                val save = canvas.save()
                canvas.translate(x, top)
                layout.draw(canvas)
                canvas.restoreToCount(save)
                return layout.height
            }

            fun footerText() =
                "ConsentMate ${report.id} · ${when { ConsentReportLocalization.isKannada(languageCode) -> "ಪುಟ"; ConsentReportLocalization.isHindi(languageCode) -> "पृष्ठ"; ConsentReportLocalization.isMarathi(languageCode) -> "पृष्ठ"; else -> "Page" }} $pageNumber"

            fun drawFooter() {
                drawShapedTextAt(footerText(), footerPaint, margin, pageHeight - 38f, maxTextWidth.toInt())
            }

            // Shape every banner line through StaticLayout so Devanagari conjuncts,
            // matras, and wrapping are preserved in the PDF header as well as the body.
            val titleText = "ConsentMate — ${report.title}"
            val classificationText =
                "${ConsentReportLocalization.classification(report.format, languageCode)} · ${report.id} · ${report.utcIsoTimestamp}"
            val noticeText = if (report.isSimulated) {
                ConsentReportLocalization.syntheticWatermark(languageCode)
            } else if (ConsentReportLocalization.isKannada(languageCode)) {
                "ದಾಖಲಿಸಿದ ನಿರ್ಧಾರಗಳು ಸಂಬಂಧಿತ ಸಮಯಕ್ಕೆ ಮಾತ್ರ — ಹಿಂಪಡೆಯಲಾಗದ ಅಥವಾ ಸಾರ್ವತ್ರಿಕ ಒಪ್ಪಿಗೆ ಅಲ್ಲ"
            } else if (ConsentReportLocalization.isHindi(languageCode)) {
                "दर्ज निर्णय केवल संबंधित समय के लिए हैं — अपरिवर्तनीय या सार्वभौमिक सहमति नहीं"
            } else if (ConsentReportLocalization.isMarathi(languageCode)) {
                "नोंदवलेले निर्णय केवळ संबंधित वेळेसाठी — अपरिवर्तनीय किंवा सार्वत्रिक संमती नाही"
            } else {
                "Recorded Decisions at Relevant Time Only — Not Irrevocable or Universal Consent"
            }
            val syntheticDetailText = if (report.isSimulated) {
                if (ConsentReportLocalization.isKannada(languageCode)) {
                    "ದಾಖಲಿಸಿದ ನಿರ್ಧಾರಗಳು ಸಂಬಂಧಿತ ಸಮಯಕ್ಕೆ ಮಾತ್ರ — ಕೃತಕ ಪರೀಕ್ಷಾ ದಾಖಲೆ"
                } else if (ConsentReportLocalization.isHindi(languageCode)) {
                    "दर्ज निर्णय केवल संबंधित समय के लिए — कृत्रिम परीक्षण रिकॉर्ड"
                } else if (ConsentReportLocalization.isMarathi(languageCode)) {
                    "नोंदवलेले निर्णय केवळ संबंधित वेळेसाठी — कृत्रिम चाचणी नोंद"
                } else {
                    "Recorded Decisions at Relevant Time Only — Synthetic Test Record"
                }
            } else null

            val titleLayout = makeTextLayout(titleText, titlePaint, maxTextWidth.toInt())
            val classificationLayout = makeTextLayout(classificationText, subtitlePaint, maxTextWidth.toInt())
            val noticeLayout = makeTextLayout(noticeText, subtitlePaint, maxTextWidth.toInt())
            val syntheticDetailLayout = syntheticDetailText?.let {
                makeTextLayout(it, subtitlePaint, maxTextWidth.toInt())
            }

            var headerY = 10f
            val titleTop = headerY
            headerY += titleLayout.height + 3f
            val classificationTop = headerY
            headerY += classificationLayout.height + 2f
            val noticeTop = headerY
            headerY += noticeLayout.height + 2f
            val syntheticDetailTop = headerY
            if (syntheticDetailLayout != null) headerY += syntheticDetailLayout.height + 2f
            val headerHeight = (headerY + 6f).coerceAtLeast(96f)

            canvas.drawRect(0f, 0f, pageWidth.toFloat(), headerHeight, headerPaint)
            drawShapedTextAt(titleText, titlePaint, margin, titleTop, maxTextWidth.toInt())
            drawShapedTextAt(classificationText, subtitlePaint, margin, classificationTop, maxTextWidth.toInt())
            drawShapedTextAt(noticeText, subtitlePaint, margin, noticeTop, maxTextWidth.toInt())
            syntheticDetailText?.let {
                drawShapedTextAt(it, subtitlePaint, margin, syntheticDetailTop, maxTextWidth.toInt())
            }

            var y = headerHeight + 20f

            fun ensureSpace(needed: Float) {
                if (y + needed > pageHeight - 54f) {
                    drawFooter()
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 48f
                }
            }

            fun drawShapedParagraph(text: String, paint: Paint) {
                if (text.isEmpty()) {
                    ensureSpace(16f)
                    y += 14f
                    return
                }
                val textPaint = TextPaint(paint)
                val layout = StaticLayout.Builder
                    .obtain(text, 0, text.length, textPaint, maxTextWidth.toInt())
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setIncludePad(false)
                    .build()

                for (lineIndex in 0 until layout.lineCount) {
                    val lineTop = layout.getLineTop(lineIndex)
                    val lineBottom = layout.getLineBottom(lineIndex)
                    val lineHeight = (lineBottom - lineTop).toFloat().coerceAtLeast(14f)
                    ensureSpace(lineHeight + 1f)

                    // Draw the complete shaped paragraph through a one-line clip. This
                    // preserves Devanagari shaping while allowing page breaks between lines.
                    val save = canvas.save()
                    canvas.translate(margin, y - lineTop)
                    canvas.clipRect(
                        0f,
                        lineTop.toFloat(),
                        maxTextWidth,
                        lineBottom.toFloat()
                    )
                    layout.draw(canvas)
                    canvas.restoreToCount(save)
                    y += lineHeight
                }
            }

            report.previewSections.forEach { (heading, content) ->
                ensureSpace(20f)
                drawShapedParagraph(heading, sectionTitlePaint)
                y += 4f

                content.split("\n").forEach { paragraph ->
                    drawShapedParagraph(paragraph, bodyPaint)
                }
                y += 10f
            }

            drawFooter()
            pdf.finishPage(page)

            writeOutputAtomically(file) { output ->
                pdf.writeTo(output)
            }
        } catch (failure: IllegalStateException) {
            if (ConsentReportLocalization.isLocalized(languageCode)) throw failure
            writeFallbackAsciiPdf(file, report, languageCode)
        } finally {
            pdf.close()
        }
    }

    private fun writeFallbackAsciiPdf(file: File, report: ConsentReport, languageCode: String) {
        val header = buildList {
            add("ConsentMate - ${report.title}")
            add("${ConsentReportLocalization.classification(report.format, languageCode)} | ${report.id} | ${report.utcIsoTimestamp}")
            if (report.isSimulated) {
                add("DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE")
            }
            report.previewSections.forEach { (k, v) ->
                add("$k: ${v.replace('\n', ' ').take(180)}")
            }
        }
        val streamContent = buildString {
            appendLine("BT /F1 11 Tf 40 780 Td")
            header.take(40).forEach { line ->
                val clean = line.replace("\\", "\\\\").replace("(", "[").replace(")", "]")
                appendLine("($clean) Tj 0 -14 Td")
            }
            append("ET")
        }
        val pdfBytes = """
            %PDF-1.4
            1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj
            2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj
            3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj
            4 0 obj << /Length ${streamContent.toByteArray(Charsets.UTF_8).size} >> stream
            $streamContent
            endstream endobj
            5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj
            trailer << /Root 1 0 R >>
            %%EOF
        """.trimIndent().toByteArray(Charsets.UTF_8)
        writeBytesAtomically(file, pdfBytes)
    }

    private fun buildDocxBytes(report: ConsentReport, languageCode: String): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            val bodyXml = buildString {
                if (report.isSimulated) {
                    append(docParagraph(ConsentReportLocalization.syntheticWatermark(languageCode), bold = true, languageCode = languageCode))
                }
                append(docParagraph("ConsentMate — ${report.title}", bold = true, languageCode = languageCode))
                append(docParagraph(when {
                    ConsentReportLocalization.isKannada(languageCode) -> "ವರ್ಗೀಕರಣ: ${ConsentReportLocalization.classification(report.format, languageCode)} (ಸಂಪಾದಿಸಬಹುದಾದ Word ದಾಖಲೆ)"
                    ConsentReportLocalization.isHindi(languageCode) -> "वर्गीकरण: ${ConsentReportLocalization.classification(report.format, languageCode)} (संपादन योग्य Word दस्तावेज़)"
                    ConsentReportLocalization.isMarathi(languageCode) -> "वर्गीकरण: ${ConsentReportLocalization.classification(report.format, languageCode)} (संपादनयोग्य Word दस्तऐवज)"
                    else -> "Classification: ${report.format.classificationLabel} (Editable Word Document)"
                }, bold = true, languageCode = languageCode))
                append(docParagraph(when {
                    ConsentReportLocalization.isKannada(languageCode) -> "ಸೂಚನೆ: " + ConsentReportLocalization.nonIrrevocableNotice(languageCode)
                    ConsentReportLocalization.isHindi(languageCode) -> ConsentReportLocalization.nonIrrevocableNotice(languageCode)
                    ConsentReportLocalization.isMarathi(languageCode) -> ConsentReportLocalization.nonIrrevocableNotice(languageCode)
                    else -> "Notice: Recorded selections represent participants' recorded decisions at the relevant time only — NOT irrevocable permission, universal consent, or proof of continuing consent."
                }, bold = true, languageCode = languageCode))
                append(docParagraph(when {
                    ConsentReportLocalization.isKannada(languageCode) -> "ವರದಿ ID: ${report.id} | ಸೆಷನ್: ${report.sessionId} | UTC: ${report.utcIsoTimestamp}"
                    ConsentReportLocalization.isHindi(languageCode) -> "रिपोर्ट ID: ${report.id} | सत्र: ${report.sessionId} | UTC: ${report.utcIsoTimestamp}"
                    ConsentReportLocalization.isMarathi(languageCode) -> "अहवाल ID: ${report.id} | सत्र: ${report.sessionId} | UTC: ${report.utcIsoTimestamp}"
                    else -> "Report ID: ${report.id} | Session: ${report.sessionId} | UTC: ${report.utcIsoTimestamp}"
                }, bold = false, languageCode = languageCode))
                append(docParagraph(when {
                    ConsentReportLocalization.isKannada(languageCode) -> "ದಾಖಲೆ SHA-256: ${report.recordSha256}"
                    ConsentReportLocalization.isHindi(languageCode) -> "रिकॉर्ड SHA-256: ${report.recordSha256}"
                    ConsentReportLocalization.isMarathi(languageCode) -> "नोंद SHA-256: ${report.recordSha256}"
                    else -> "Record SHA-256: ${report.recordSha256}"
                }, bold = false, languageCode = languageCode))
                report.previewSections.forEach { (heading, content) ->
                    append(docParagraph("", bold = false, languageCode = languageCode))
                    append(docParagraph(heading, bold = true, languageCode = languageCode))
                    content.split("\n").forEach { line ->
                        append(docParagraph(line, bold = false, languageCode = languageCode))
                    }
                }
            }

            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $bodyXml
    <w:sectPr/>
  </w:body>
</w:document>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()
        }
        return baos.toByteArray()
    }

    private fun docParagraph(text: String, bold: Boolean, languageCode: String): String {
        val escaped = xmlEscape(text)
        val languageProperty = when (languageCode) {
            "hi-IN" -> "<w:lang w:val=\"hi-IN\"/>"
            "kn-IN" -> "<w:lang w:val=\"kn-IN\"/>"
            "mr-IN" -> "<w:lang w:val=\"mr-IN\"/>"
            else -> ""
        }
        val runProperties = if (bold || languageProperty.isNotEmpty()) {
            "<w:rPr>" + languageProperty + (if (bold) "<w:b/>" else "") + "</w:rPr>"
        } else {
            ""
        }
        return "<w:p><w:r>$runProperties<w:t xml:space=\"preserve\">$escaped</w:t></w:r></w:p>"
    }

    private fun buildXlsxBytes(report: ConsentReport, version: SessionRecordVersion, languageCode: String): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="ConsentMateRecord" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            val rows = mutableListOf<List<String>>()
            if (report.isSimulated) {
                rows.add(listOf(ConsentReportLocalization.syntheticWatermark(languageCode)))
            }
            rows.add(listOf(when {
                ConsentReportLocalization.isKannada(languageCode) -> "ConsentMate ವರದಿ ರಫ್ತು"
                ConsentReportLocalization.isHindi(languageCode) -> "ConsentMate रिकॉर्ड निर्यात"
                ConsentReportLocalization.isMarathi(languageCode) -> "ConsentMate नोंद निर्यात"
                else -> "ConsentMate Record Export"
            }, ConsentReportLocalization.classification(report.format, languageCode), report.id, report.utcIsoTimestamp))
            rows.add(listOf(when {
                ConsentReportLocalization.isKannada(languageCode) -> "ವ್ಯಾಪ್ತಿ ಸೂಚನೆ"
                ConsentReportLocalization.isHindi(languageCode) -> "व्याप्ती सूचना"
                ConsentReportLocalization.isMarathi(languageCode) -> "व्याप्ती सूचना"
                else -> "Scope Notice"
            }, ConsentReportLocalization.nonIrrevocableNotice(languageCode)))
            rows.add(when {
                ConsentReportLocalization.isKannada(languageCode) -> listOf("ವಿಭಾಗ", "ವಿವರ / ವಿಷಯ")
                ConsentReportLocalization.isHindi(languageCode) -> listOf("अनुभाग", "विवरण / सामग्री")
                ConsentReportLocalization.isMarathi(languageCode) -> listOf("विभाग", "तपशील / मजकूर")
                else -> listOf("Section", "Detail / Content")
            })
            report.previewSections.forEach { (section, body) ->
                rows.add(listOf(section, body.replace("\n", " | ")))
            }
            rows.add(listOf(""))
            rows.add(when {
                ConsentReportLocalization.isKannada(languageCode) -> listOf("ಅಂಶ ID", "ವರ್ಗ", "ಶೀರ್ಷಿಕೆ", "ಒಟ್ಟು ಸ್ಥಿತಿ", "ಸ್ಥಳೀಯ ಆಯ್ಕೆ", "ಪಾಲುದಾರರ ಆಯ್ಕೆ", "ಷರತ್ತುಗಳು", "ಟಿಪ್ಪಣಿ")
                ConsentReportLocalization.isHindi(languageCode) -> listOf("पैरामीटर ID", "श्रेणी", "शीर्षक", "संयुक्त स्थिति", "स्थानीय चयन", "साथी का चयन", "शर्तें", "टिप्पणी")
                ConsentReportLocalization.isMarathi(languageCode) -> listOf("घटक ID", "वर्ग", "शीर्षक", "एकत्रित स्थिती", "स्थानिक निवड", "भागीदाराची निवड", "अटी", "नोंद")
                else -> listOf("Parameter ID", "Category", "Title", "Combined Status", "Local Vote", "Partner Vote", "Conditions", "Note")
            })
            version.parameterSnapshot.forEach { param ->
                val condStr = param.conditions.joinToString("; ") {
                    "${ConsentReportLocalization.condition(it.type, languageCode)}: ${it.description} (" +
                        (when { ConsentReportLocalization.isKannada(languageCode) -> "ಸ್ಥಳೀಯ="; ConsentReportLocalization.isMarathi(languageCode) -> "स्थानिक="; else -> "स्थानीय=" }) +
                        ConsentReportLocalization.acknowledgement(it.localAck, languageCode) + ", " +
                        (when { ConsentReportLocalization.isKannada(languageCode) -> "ಪಾಲುದಾರ="; ConsentReportLocalization.isMarathi(languageCode) -> "भागीदार="; else -> "साथी=" }) +
                        ConsentReportLocalization.acknowledgement(it.partnerAck, languageCode) + ")"
                }
                rows.add(
                    listOf(
                        param.id,
                        ConsentReportLocalization.category(param.category, languageCode),
                        ConsentReportLocalization.activityTitle(param.id, param.title, languageCode),
                        ConsentReportLocalization.parameterStatus(param, languageCode),
                        ConsentReportLocalization.vote(param.localVote, languageCode),
                        ConsentReportLocalization.vote(param.partnerVote, languageCode),
                        condStr,
                        param.note
                    )
                )
            }

            val sheetRowsXml = buildString {
                rows.forEachIndexed { rIdx, cols ->
                    val rowNum = rIdx + 1
                    append("<row r=\"$rowNum\">")
                    cols.forEachIndexed { cIdx, cellVal ->
                        val colLetter = ('A' + cIdx).toString()
                        append("<c r=\"$colLetter$rowNum\" t=\"inlineStr\"><is><t>${xmlEscape(cellVal)}</t></is></c>")
                    }
                    append("</row>")
                }
            }

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    $sheetRowsXml
  </sheetData>
</worksheet>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()
        }
        return baos.toByteArray()
    }

    /**
     * Escape user-controlled report text for OpenXML while removing code points
     * forbidden by XML 1.0. Invalid control characters or unpaired surrogates
     * must not make an otherwise valid DOCX/XLSX package unreadable.
     */
    private fun xmlEscape(value: String): String {
        val xmlSafe = buildString(value.length) {
            var index = 0
            while (index < value.length) {
                val current = value[index]
                val codePoint = when {
                    Character.isHighSurrogate(current) &&
                        index + 1 < value.length &&
                        Character.isLowSurrogate(value[index + 1]) ->
                        Character.toCodePoint(current, value[index + 1])
                    Character.isSurrogate(current) -> -1
                    else -> current.code
                }
                val allowed = codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
                    codePoint in 0x20..0xD7FF ||
                    codePoint in 0xE000..0xFFFD ||
                    codePoint in 0x10000..0x10FFFF
                if (allowed) appendCodePoint(codePoint)
                index += if (codePoint > 0xFFFF) 2 else 1
            }
        }
        return xmlSafe.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
