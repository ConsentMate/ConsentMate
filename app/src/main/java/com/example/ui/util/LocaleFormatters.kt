package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.R
import com.example.domain.model.AppLanguage
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

object PublisherContacts {
    const val NAME = "Er. Tapan Jatakia (C. Eng.)"
    const val ROLE = "Independent Cyber Litigation Advisor | Independent Cyber Security Advisor"
    const val PRIMARY_EMAIL = "cyber.litigation.advisor@gmail.com"
    const val SECONDARY_EMAIL = "ertapanjatakia@datamail.in"

    fun launchEmailIntent(context: Context, emailAddress: String, subject: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$emailAddress")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                context.getString(R.string.email_client_unavailable),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

object LocaleFormatters {
    fun formatDate(millis: Long, language: AppLanguage): String {
        val formatter = DateFormat.getDateInstance(DateFormat.MEDIUM, language.toLocale())
        return formatter.format(Date(millis))
    }

    fun formatDateTime(millis: Long, language: AppLanguage): String {
        val formatter = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            language.toLocale()
        )
        return formatter.format(Date(millis))
    }

    fun formatInteger(value: Int, language: AppLanguage): String {
        return NumberFormat.getIntegerInstance(language.toLocale()).format(value)
    }

    fun formatPercent(percent: Int, language: AppLanguage): String {
        val nf = NumberFormat.getPercentInstance(language.toLocale()).apply {
            maximumFractionDigits = 0
        }
        return nf.format(percent / 100.0)
    }
}
