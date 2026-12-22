package com.example

import com.example.data.repository.WorkspaceSerializer
import org.junit.Assert.assertThrows
import org.junit.Test

class WorkspaceSerializerTest {

    @Test
    fun `empty workspace payload is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("")
        }
    }

    @Test
    fun `workspace without exactly one session header is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("EVENT|evt-1")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner\n" +
                    "SESSION|two|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
            )
        }
    }

    @Test
    fun `unknown and truncated workspace records are rejected`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nUNRECOGNISED|payload")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nEVENT|evt-1")
        }
    }
    @Test
    fun `invalid session enums booleans and numbers are rejected instead of defaulted`() {
        val valid = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|READY|", "|UNKNOWN_STATUS|"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|false|false|", "|perhaps|false|"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|0|UNCOMMITTED|", "|not-a-number|UNCOMMITTED|"))
        }
    }

    @Test
    fun `extra fields are rejected to prevent ambiguous record parsing`() {
        val valid = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$valid|unexpected")
        }
    }

    @Test
    fun `confirmed version without complete signature metadata is rejected`() {
        val session = "SESSION|one|READY|Partner|1|record-hash|digest|true|false|digest||false|IDLE||||0|local|partner"
        val version = listOf(
            "VERSION", "1", "100", "utc", "confirmed", "false", "GENESIS",
            "record-hash", "digest", "true", "false", "100", "", "", "",
            "", "", "", "utc", "timezone", "+05:30"
        ).joinToString("|")
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\n$version")
        }
    }

    @Test
    fun `session confirmation digest must match the active digest`() {
        val invalid = "SESSION|one|READY|Partner|0|UNCOMMITTED|active-digest|true|false|stale-digest||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(invalid)
        }
    }

    @Test
    fun `unknown and incomplete workspace escape sequences are rejected`() {
        val base = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(base.replace("Partner", "Bad\\qName"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(base.replace("Partner", "Trailing\\"))
        }
    }

    @Test
    fun `negative session counters and out of range event coordinates are rejected`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||-1|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(session)
        }

        val validSession = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        val invalidEvent = listOf(
            "EVENT", "evt-1", "100", "utc", "timezone", "10", "", "91.0", "20.0",
            "3.0", "", "SESSION", "title", "detail", "false", "false", "tag"
        ).joinToString("|")
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$validSession\n$invalidEvent")
        }
    }

}
