package com.ipv.pos.data.sync

import com.ipv.pos.data.sync.JsonFields.bool
import com.ipv.pos.data.sync.JsonFields.dbl
import com.ipv.pos.data.sync.JsonFields.int
import com.ipv.pos.data.sync.JsonFields.str
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests JVM de los DTOs del protocolo de sync (encode/decode manual, sin plugin). */
class SyncDtosTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test fun `push request roundtrip`() {
        val payload = buildJsonObject { put("sku", "P-1"); put("sale_price", 3.5) }
        val req = SyncPushRequest("dev-123", listOf(
            SyncPushItem("products", "id-1", "INSERT", payload, 1700000000000L),
            SyncPushItem("customers", "id-2", "UPDATE", JsonObject(emptyMap()), 1700000000001L),
        ))
        val el = req.toJson()
        val back = SyncPushRequest.fromJson(el)
        assertEquals("dev-123", back.device_id)
        assertEquals(2, back.batch.size)
        assertEquals("products", back.batch[0].entity)
        assertEquals("INSERT", back.batch[0].operation)
        assertEquals(1700000000000L, back.batch[0].queued_at)
        assertEquals("P-1", (back.batch[0].payload as JsonObject)["sku"]
            ?.let { (it as JsonPrimitive).content })
    }

    @Test fun `push response parsea rechazados`() {
        val el = json.parseToJsonElement(
            """{"accepted":3,"rejected":[{"entity":"products","entity_id":"x","reason":"conflicto"}]}"""
        )
        val r = SyncPushResponse.fromJson(el)
        assertEquals(3, r.accepted)
        assertEquals(1, r.rejected.size)
        assertEquals("conflicto", r.rejected[0].reason)
    }

    @Test fun `pull response parsea cambios cursor y has_more`() {
        val el = json.parseToJsonElement(
            """{"changes":[{"entity":"products","entity_id":"p1","operation":"UPDATE",
                "payload":{"name":"Arroz"},"version":5,"updated_at":1700000000000}],
                "cursor":"hlc-42","has_more":true}"""
        )
        val r = SyncPullResponse.fromJson(el)
        assertEquals("hlc-42", r.cursor)
        assertTrue(r.has_more)
        assertEquals(1, r.changes.size)
        assertEquals("products", r.changes[0].entity)
        assertEquals(5, r.changes[0].version)
        assertEquals(1700000000000L, r.changes[0].updated_at)
    }

    @Test fun `pull vacio y defaults tolerantes`() {
        val r = SyncPullResponse.fromJson(json.parseToJsonElement("{}"))
        assertTrue(r.changes.isEmpty())
        assertEquals("", r.cursor)
        assertFalse(r.has_more)
    }

    @Test fun `health response`() {
        val r = SyncHealthResponse.fromJson(
            json.parseToJsonElement("""{"ok":true,"server_time":1700000000000,"protocol":1}""")
        )
        assertTrue(r.ok)
        assertEquals(1, r.protocol)
    }

    @Test fun `JsonFields extrae tipos del payload`() {
        val p = buildJsonObject {
            put("name", "Arroz"); put("price", 3.5); put("qty", 10); put("flag", true)
        }
        assertEquals("Arroz", p.str("name"))
        assertEquals(3.5, p.dbl("price")!!, 0.001)
        assertEquals(10, p.int("qty"))
        assertEquals(true, p.bool("flag"))
        assertEquals(null, p.str("missing"))
    }
}
