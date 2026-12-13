package org.mth.json

import com.eclipsesource.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

public class FactoryTest {

    public enum class Status { ACTIVE, PENDING }

    @Test
    public fun `test toJsonValue with all supported scalar types`() {
        assertEquals(Json.NULL, null.toJsonValue())
        assertEquals(Json.value("test"), "test".toJsonValue())
        assertEquals(Json.value(true), true.toJsonValue())
        assertEquals(Json.value(false), false.toJsonValue())
        assertEquals(Json.value(42), 42.toByte().toJsonValue())
        assertEquals(Json.value(42), 42.toShort().toJsonValue())
        assertEquals(Json.value(42), 42.toInt().toJsonValue())
        assertEquals(Json.value(100L), 100L.toJsonValue())
        assertEquals(Json.value(3.14f), 3.14f.toJsonValue())
        assertEquals(Json.value(2.71828), 2.71828.toJsonValue())
        assertEquals(Json.value("ACTIVE"), Status.ACTIVE.toJsonValue())
        assertEquals(Json.value("PENDING"), Status.PENDING.toJsonValue())

        val jsonVal = Json.value("pre-existing")
        assertEquals(jsonVal, jsonVal.toJsonValue())
    }

    @Test
    public fun `test toJsonValue with collections and maps`() {
        // Map to JsonObject
        val map = mapOf("key1" to "value1", "key2" to 123)
        val jsonObject = map.toJsonObject()
        assertEquals("value1", jsonObject.get("key1").stringOrNull())
        assertEquals(123, jsonObject.getInt("key2", 0))

        // Iterable, Array, Sequence to JsonArray
        val list = listOf("a", "b", "c")
        val jsonArrayFromList = list.toJsonArray()
        assertEquals(3, jsonArrayFromList.size())
        assertEquals("a", jsonArrayFromList.get(0).asString())

        val array = arrayOf(1, 2, 3)
        val jsonArrayFromArray = array.toJsonValue().asArray()
        assertEquals(3, jsonArrayFromArray.size())

        val sequence = sequenceOf(true, false)
        val jsonArrayFromSeq = sequence.toJsonValue().asArray()
        assertEquals(2, jsonArrayFromSeq.size())
        assertTrue(jsonArrayFromSeq.get(0).asBoolean())
    }

    @Test
    public fun `test toJsonValue throws on invalid types or keys`() {
        assertThrows<IllegalArgumentException> {
            Any().toJsonValue()
        }

        // Map con chiave non stringa
        val invalidMap = mapOf(123 to "value")
        assertThrows<IllegalArgumentException> {
            invalidMap.toJsonValue()
        }
    }

    @Test
    public fun `test jsonObject factory and DSL builder`() {
        val obj = jsonObject {
            "name" to "Mario"
            "age" to 30
            "active" to true
            "nullField" to null
            "tags" to listOf("kotlin", "json")

            "address" toObject {
                "city" to "Milano"
                "zip" to "20100"
            }

            "skills" toArray {
                add("Programming")
                add(10)
                addObject {
                    "level" to "Expert"
                }
            }
        }

        assertEquals("Mario", obj["name"].stringOrNull())
        assertEquals(30, obj.getInt("age", 0))
        assertTrue(obj.getBoolean("active", false))
        assertTrue(obj.get("nullField")!!.isNull)

        val address = obj.get("address")?.asObject()
        assertEquals("Milano", address!!["city"].stringOrNull())

        val skills = obj.get("skills")!!.asArray()
        assertEquals(3, skills.size())
        assertEquals("Programming", skills.get(0).asString())
        assertEquals("Expert", skills.get(2).asObject()["level"].stringOrNull())
    }

    @Test
    public fun `test jsonArray factory and DSL builder`() {
        val arr = jsonArray {
            add("item1")
            add(42)
            addObject {
                "nestedKey" to "nestedValue"
            }
            addArray {
                add(1)
                add(2)
            }
        }

        assertEquals(4, arr.size())
        assertEquals("item1", arr.get(0).asString())
        assertEquals(42, arr.get(1).asInt())
        assertEquals("nestedValue", arr.get(2).asObject()["nestedKey"].stringOrNull())
        assertEquals(2, arr.get(3).asArray().size())
    }

    @Test
    public fun `test jsonObjectOf factory function`() {
        val obj = jsonObjectOf(
            "id" to 1,
            "title" to "Test",
            "metadata" to null
        )

        assertEquals(1, obj.getInt("id", 0))
        assertEquals("Test", obj["title"].stringOrNull())
        assertTrue(obj.get("metadata")!!.isNull)
    }

    @Test
    public fun `test jsonArrayOf factory function`() {
        val arr = jsonArrayOf("apple", 5, true, null)

        assertEquals(4, arr.size())
        assertEquals("apple", arr.get(0).asString())
        assertEquals(5, arr.get(1).asInt())
        assertTrue(arr.get(2).asBoolean())
        assertTrue(arr.get(3).isNull)
    }
}