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

}
