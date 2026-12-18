/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.genai.kotlin

import com.google.genai.kotlin.types.Content
import com.google.genai.kotlin.types.GenerateContentConfig
import com.google.genai.kotlin.types.Part
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonUnquotedLiteral
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

class CommonTest {

  @Test
  fun testSetValueByPath_simpleObject() {
    val data = mutableMapOf<String, Any?>()
    Common.setValueByPath(data, arrayOf("a", "b"), "v")

    // Expected: {"a": {"b": "v"}}
    val aNode = data["a"] as Map<*, *>
    assertEquals("v", aNode["b"])
  }

  @Test
  fun testSetValueByPath_arrayObject() {
    val data = mutableMapOf<String, Any?>()
    Common.setValueByPath(data, arrayOf("a", "b[]", "c"), listOf("v1", "v2"))

    // Expected: {"a": {"b": [{"c": "v1"}, {"c": "v2"}]}}
    val aNode = data["a"] as Map<*, *>
    val bArray = aNode["b"] as List<*>

    val firstElement = bArray[0] as Map<*, *>
    val secondElement = bArray[1] as Map<*, *>

    assertEquals("v1", firstElement["c"])
    assertEquals("v2", secondElement["c"])
  }

  @Test
  fun testSetValueByPath_arrayObject_existing() {
    val data = mutableMapOf<String, Any?>()
    Common.setValueByPath(data, arrayOf("a", "b[]", "c"), listOf("v1", "v2"))
    Common.setValueByPath(data, arrayOf("a", "b[]", "d"), "v3")

    // Expected: {"a": {"b": [{"c": "v1", "d": "v3"}, {"c": "v2", "d": "v3"}]}}
    val aNode = data["a"] as Map<*, *>
    val bArray = aNode["b"] as List<*>

    val firstElement = bArray[0] as Map<*, *>
    val secondElement = bArray[1] as Map<*, *>

    assertEquals("v1", firstElement["c"])
    assertEquals("v2", secondElement["c"])
    assertEquals("v3", firstElement["d"])
    assertEquals("v3", secondElement["d"])
  }

  @Test
  fun testSetValueByPath_firstArrayElement() {
    val data = mutableMapOf<String, Any?>()
    Common.setValueByPath(data, arrayOf("a", "b[0]", "c"), "v")

    // Expected: {"a": {"b": [{"c": "v"}]}}
    val aNode = data["a"] as Map<*, *>
    val bArray = aNode["b"] as List<*>
    val firstElement = bArray[0] as Map<*, *>

    assertEquals("v", firstElement["c"])
  }

  @Test
  fun testSetValueByPath_selfKey() {
    val data = mutableMapOf<String, Any?>("a" to mutableMapOf("b" to mutableMapOf<String, Any?>()))
    val value = mutableMapOf<String, Any?>("c" to "v")
    Common.setValueByPath(data, arrayOf("_self"), value)

    // Expected: {"a": {"b": {"c": "v"}}}
    val aNode = data["a"] as Map<*, *>

    assertEquals(emptyMap<Any, Any>(), aNode["b"])
    assertEquals("v", data["c"])
  }

  @Test
  fun testSetValueByPath_selfKey_deepMerge() {
    val data =
      mutableMapOf<String, Any?>(
        "a" to
          mutableMapOf<String, Any?>("b" to "v1", "c" to mutableMapOf<String, Any?>("d" to "v2"))
      )
    val value = mapOf("a" to mapOf("c" to mapOf("e" to "v3"), "f" to "v4"), "g" to "v5")
    Common.setValueByPath(data, arrayOf("_self"), value)

    val aNode = data["a"] as Map<*, *>
    assertEquals("v1", aNode["b"])
    assertEquals("v4", aNode["f"])

    val cNode = aNode["c"] as Map<*, *>
    assertEquals("v2", cNode["d"])
    assertEquals("v3", cNode["e"])

    assertEquals("v5", data["g"])
  }

  @Test
  fun testSetValueByPath_regularKey_deepMerge() {
    val data =
      mutableMapOf<String, Any?>(
        "target" to
          mutableMapOf<String, Any?>("b" to "v1", "c" to mutableMapOf<String, Any?>("d" to "v2"))
      )
    val value = mapOf("c" to mapOf("e" to "v3"), "f" to "v4")
    Common.setValueByPath(data, arrayOf("target"), value)

    val targetNode = data["target"] as Map<*, *>
    assertEquals("v1", targetNode["b"])
    assertEquals("v4", targetNode["f"])

    val cNode = targetNode["c"] as Map<*, *>
    assertEquals("v2", cNode["d"])
    assertEquals("v3", cNode["e"])
  }

  @Test
  fun testGetValueByPath_simpleObject() {
    // {"a": {"b": "v"}}
    val data = mapOf("a" to mapOf("b" to "v"))
    assertEquals("v", Common.getValueByPath(data, arrayOf("a", "b")))
  }

  @Test
  fun testGetValueByPath_arrayObject() {
    // {"a": {"b": [{"c": "v1"}, {"c": "v2"}]}}
    val data = mapOf("a" to mapOf("b" to listOf(mapOf("c" to "v1"), mapOf("c" to "v2"))))

    val result = Common.getValueByPath(data, arrayOf("a", "b[]", "c")) as List<*>
    assertEquals("v1", result[0])
    assertEquals("v2", result[1])
  }

  @Test
  fun testGetValueByPath_firstArrayElement() {
    // {"a": {"b": [{"c": "v"}]}}
    val data = mapOf("a" to mapOf("b" to listOf(mapOf("c" to "v"))))
    assertEquals("v", Common.getValueByPath(data, arrayOf("a", "b[0]", "c")))
  }

  @Test
  fun testGetValueByPath_notFound() {
    val data = emptyMap<String, Any?>()
    assertNull(Common.getValueByPath(data, arrayOf("a", "b")))
  }

  @Test
  fun testGetValueByPath_nullObject() {
    assertNull(Common.getValueByPath(null, arrayOf("a", "b")))
  }

  @Test
  fun testGetValueByPath_self() {
    val data = mapOf("test" to "value")
    assertEquals(data, Common.getValueByPath(data, arrayOf("_self")))
  }

  @Test
  fun testFormatMap_simple() {
    val data = mapOf("name" to "Alice", "age" to "30")
    val template = "My name is {name} and I am {age} years old."
    val expected = "My name is Alice and I am 30 years old."
    assertEquals(expected, Common.formatMap(template, data))
  }

  @Test
  fun testFormatMap_missingKey() {
    val data = mapOf("name" to "Bob")
    val template = "My name is {name} and I live in {city}."
    val expected = "My name is Bob and I live in {city}."
    assertEquals(expected, Common.formatMap(template, data))
  }

  @Test
  fun testFormatMap_emptyData() {
    val data = emptyMap<String, Any?>()
    val template = "This is a test."
    val expected = "This is a test."
    assertEquals(expected, Common.formatMap(template, data))
  }

  @Test
  fun testFormatMap_nullData() {
    val template = "This is a test."
    val expected = "This is a test."
    assertEquals(expected, Common.formatMap(template, null))
  }

  @Test
  fun testFormatMap_validResourcePaths() {
    val validValues =
      listOf(
        "models/gemini-2.5-flash",
        "projects/p/locations/l/cachedContents/123",
        "publishers/google/models/textembedding-gecko@003",
        "fileSearchStores/store-1/media/genai-api/blobref/global::0000:0001::abcd",
        "team..gemini-3.1-pro",
        "a\$1",
      )
    for (value in validValues) {
      assertEquals(
        "$value:generateContent",
        Common.formatMap("{name}:generateContent", mapOf("name" to value)),
      )
    }
  }

  @Test
  fun testFormatMap_preservesUnmatchedApiVersionPlaceholder() {
    assertEquals(
      "upload/{api_version}/fileSearchStores/store-1:uploadToFileSearchStore",
      Common.formatMap(
        "upload/{api_version}/{file_search_store_name}:uploadToFileSearchStore",
        mapOf("file_search_store_name" to "fileSearchStores/store-1"),
      ),
    )
  }

  @Test
  fun testFormatMap_rejectsPathTraversalAndInjection() {
    val invalidValues =
      listOf(
        "../models",
        "a/../b",
        "a/..",
        "..",
        ".",
        "./a",
        "a/.",
        "..;foo/models",
        "a/..;v=1/b",
        "..\\models",
        ".\\",
        ".. ",
        "x/.. ",
        " ",
        ".\t.",
        "a\r\nb",
        "a\u0000b",
        "%2e%2e/models",
        "%2E%2E/models",
        ".%2e/models",
        "%2e./models",
        "%2e",
        "..%2fmodels",
        "..%2Fmodels",
        "..%5cmodels",
        "%252e%252e/models",
        "abc?foo=bar",
        "abc#frag",
        "abc&foo=bar",
        "abc%3fbar",
        "abc%23bar",
        "abc%00",
        "{api_version}",
        "upload/{api_version}/files",
        "a{b}c",
      )
    for (invalid in invalidValues) {
      assertFailsWith<IllegalArgumentException>("Expected rejection for input: $invalid") {
        Common.formatMap("files/{file}", mapOf("file" to invalid))
      }
    }
  }

  @Test
  fun testIsZero_null() {
    assertTrue(Common.isZero(null))
  }

  @Test
  fun testIsZero_numbers() {
    assertTrue(Common.isZero(0))
    assertTrue(Common.isZero(0.0))
    assertTrue(Common.isZero(0f))
    assertTrue(Common.isZero(0L))
    assertTrue(Common.isZero(0.0.toBigDecimal()))

    assertFalse(Common.isZero(1))
    assertFalse(Common.isZero(-1))
    assertFalse(Common.isZero(0.00001))
  }

  @Test
  fun testIsZero_characters() {
    assertTrue(Common.isZero('\u0000'))

    assertFalse(Common.isZero('0'))
    assertFalse(Common.isZero('A'))
    assertFalse(Common.isZero(' '))
  }

  @Test
  fun testIsZero_booleans() {
    assertTrue(Common.isZero(false))

    assertFalse(Common.isZero(true))
  }

  @Test
  fun testIsZero_otherTypes() {
    assertFalse(Common.isZero("0"))
    assertFalse(Common.isZero(""))
    assertFalse(Common.isZero("false"))
    assertFalse(Common.isZero(emptyList<Any>()))
    assertFalse(Common.isZero(Any()))
  }

  @Test
  fun testMapToJsonObject_primitives() {
    val map = mapOf("stringKey" to "hello", "intKey" to 42, "booleanKey" to true, "nullKey" to null)

    // We can confidently use Json.parseToJsonElement to build the expected Object
    val expectedJson =
      Json.parseToJsonElement(
          """{"stringKey":"hello","intKey":42,"booleanKey":true,"nullKey":null}"""
        )
        .jsonObject

    assertEquals(expectedJson, Common.mapToJsonObject(map))
  }

  @Test
  fun testMapToJsonObject_nestedAndCollections() {
    val map =
      mapOf("nestedMap" to mapOf("innerKey" to "innerValue"), "listKey" to listOf("a", 1, false))

    val expectedJson =
      Json.parseToJsonElement("""{"nestedMap":{"innerKey":"innerValue"},"listKey":["a",1,false]}""")
        .jsonObject

    assertEquals(expectedJson, Common.mapToJsonObject(map))
  }

  @Test
  fun testJsonStringToMap_primitives() {
    val jsonString = """{"stringKey":"hello","intKey":42,"booleanKey":true,"nullKey":null}"""
    val result = Common.jsonStringToMap(jsonString)

    assertEquals("hello", result["stringKey"])
    assertEquals(42, result["intKey"])
    assertEquals(true, result["booleanKey"])
    assertNull(result["nullKey"])
    assertTrue(result.containsKey("nullKey"))
  }

  @Test
  fun testJsonStringToMap_nestedAndCollections() {
    val jsonString = """{"nestedMap":{"innerKey":"innerValue"},"listKey":["a",1,false]}"""
    val result = Common.jsonStringToMap(jsonString)

    val nestedMap = result["nestedMap"] as Map<*, *>
    assertEquals("innerValue", nestedMap["innerKey"])

    val listKey = result["listKey"] as List<*>
    assertEquals(3, listKey.size)
    assertEquals("a", listKey[0])
    assertEquals(1, listKey[1])
    assertEquals(false, listKey[2])
  }

  @Test
  fun testJsonStringToMap_notAnObject() {
    val jsonString = """["a", "b"]"""

    // Assert that the require(jsonElement is JsonObject) throws correctly
    assertFailsWith<IllegalArgumentException> { Common.jsonStringToMap(jsonString) }
  }

  @Test
  fun testConfigToMap_emptyConfig() {
    // A completely empty config (all defaults)
    val config = GenerateContentConfig()

    // Because explicitNulls = false, this should result in an entirely empty map!
    val map = Common.dataClassToMap(config)

    assertTrue(map.isEmpty(), "Expected empty map but got: $map")
  }

  @Test
  fun testConfigToMap_withPrimitives() {
    val config =
      GenerateContentConfig(
        temperature = 0.7,
        maxOutputTokens = 1024,
        responseMimeType = "application/json",
        stopSequences = listOf("END", "STOP"),
      )

    val map = Common.dataClassToMap(config)

    assertEquals(4, map.size)
    assertEquals(0.7, map["temperature"])
    assertEquals(1024, map["maxOutputTokens"])
    assertEquals("application/json", map["responseMimeType"])

    val stopSeq = map["stopSequences"] as List<*>
    assertEquals(2, stopSeq.size)
    assertEquals("END", stopSeq[0])
    assertEquals("STOP", stopSeq[1])
  }

  @Test
  fun testConfigToMap_withNestedDataClass() {
    val config =
      GenerateContentConfig(
        systemInstruction = Content(parts = listOf(Part(text = "You are a helpful AI.")))
      )

    val map = Common.dataClassToMap(config)

    // Verify the Content class was correctly unwrapped into dictionaries
    val systemInstructionMap = map["systemInstruction"] as Map<*, *>
    val partsList = systemInstructionMap["parts"] as List<*>
    val firstPart = partsList[0] as Map<*, *>

    assertEquals("You are a helpful AI.", firstPart["text"])
  }

  @Test
  fun testConfigToMap_withJsonObject() {
    // The user builds a raw kotlinx JsonObject
    val schema = buildJsonObject {
      put("type", "object")
      put("title", "MySchema")
    }

    val config = GenerateContentConfig(responseJsonSchema = schema)

    val map = Common.dataClassToMap(config)

    // Verify the JsonObject was safely converted into a standard MutableMap<String, Any?>
    // so that the Python generator's Common.setValueByPath can interact with it safely!
    val schemaMap = map["responseJsonSchema"] as Map<*, *>

    assertEquals("object", schemaMap["type"])
    assertEquals("MySchema", schemaMap["title"])
  }

  @Test
  fun testMapToConfig_validMap() {
    // Simulating a map returned from your server or modified by the generator
    val sourceMap = mapOf("temperature" to 0.5, "topK" to 40.0, "candidateCount" to 2)

    val config = Common.mapToDataClass<GenerateContentConfig>(sourceMap)

    assertEquals(0.5, config.temperature)
    assertEquals(40.0, config.topK)
    assertEquals(2, config.candidateCount)

    // Everything else should be null
    assertNull(config.systemInstruction)
    assertNull(config.responseMimeType)
  }

  @Test
  fun testMoveValueByPath_arrayWildcard() {
    val data =
      mutableMapOf<String, Any?>(
        "requests" to
          mutableListOf(
            mutableMapOf<String, Any?>("content" to "v1"),
            mutableMapOf<String, Any?>("content" to "v2"),
          )
      )
    val pathMap = mapOf("requests[].*" to "requests[].request.*")
    Common.moveValueByPath(data, pathMap)

    val requests = data["requests"] as List<*>
    val firstRequest = requests[0] as Map<*, *>
    val firstRequestInner = firstRequest["request"] as Map<*, *>
    assertEquals("v1", firstRequestInner["content"])
    assertFalse(firstRequest.containsKey("content"))

    val secondRequest = requests[1] as Map<*, *>
    val secondRequestInner = secondRequest["request"] as Map<*, *>
    assertEquals("v2", secondRequestInner["content"])
    assertFalse(secondRequest.containsKey("content"))
  }

  @Test
  fun testMoveValueByPath_rootWildcard() {
    val data = mutableMapOf<String, Any?>("content" to "v1", "model" to "v2")
    val pathMap = mapOf("*" to "request.*")
    Common.moveValueByPath(data, pathMap)

    val request = data["request"] as Map<*, *>
    assertEquals("v1", request["content"])
    assertEquals("v2", request["model"])
    assertFalse(data.containsKey("content"))
    assertFalse(data.containsKey("model"))
  }

  private fun assertSameTypeAndValue(label: String, expected: Any?, actual: Any?) {
    assertEquals(expected?.let { it::class }, actual?.let { it::class }, "type mismatch for $label")
    if (expected is Double && actual is Double) {
      if (expected.isNaN()) {
        assertTrue(actual.isNaN(), "expected NaN for $label")
      } else {
        assertEquals(expected.toRawBits(), actual.toRawBits(), "bits mismatch for $label")
      }
    } else {
      assertEquals(expected, actual, "value mismatch for $label")
    }
  }

  @Test
  fun testJsonStringToMap_numberFormatResultTypes() {
    val parsed =
      Common.jsonStringToMap(
        """{
          "zero": 0,
          "negZero": -0,
          "intMin": ${Int.MIN_VALUE},
          "intMax": ${Int.MAX_VALUE},
          "aboveIntMax": ${Int.MAX_VALUE.toLong() + 1L},
          "belowIntMin": ${Int.MIN_VALUE.toLong() - 1L},
          "longMin": ${Long.MIN_VALUE},
          "longMax": ${Long.MAX_VALUE},
          "zeroDot": 0.0,
          "negZeroDot": -0.0,
          "smallFloat": 0.2,
          "negFloat": -0.0123456789,
          "pi": 3.141592653589793,
          "wholeDot": 1.0,
          "dotExpPos": 1.5e2,
          "dotExpNeg": 1.5e-5,
          "dotExpZero": 1.0E+0,
          "largeDot": 12345678901234567890.5,
          "dotOverflow": 1.0e309,
          "negDotOverflow": -1.0e309,
          "dotUnderflow": 1.0e-400,
          "expInt": 1e5,
          "expLong": 1e12,
          "expFrac": 1e-5,
          "expOverflow": 1e309,
          "nan": NaN,
          "inf": Infinity,
          "negInf": -Infinity,
          "strInt": "42",
          "strFloat": "3.14"
        }"""
      )

    assertSameTypeAndValue("zero", 0, parsed["zero"])
    assertSameTypeAndValue("negZero", 0, parsed["negZero"])
    assertSameTypeAndValue("intMin", Int.MIN_VALUE, parsed["intMin"])
    assertSameTypeAndValue("intMax", Int.MAX_VALUE, parsed["intMax"])
    assertSameTypeAndValue("aboveIntMax", Int.MAX_VALUE.toLong() + 1L, parsed["aboveIntMax"])
    assertSameTypeAndValue("belowIntMin", Int.MIN_VALUE.toLong() - 1L, parsed["belowIntMin"])
    assertSameTypeAndValue("longMin", Long.MIN_VALUE, parsed["longMin"])
    assertSameTypeAndValue("longMax", Long.MAX_VALUE, parsed["longMax"])
    assertSameTypeAndValue("zeroDot", 0.0, parsed["zeroDot"])
    assertSameTypeAndValue("negZeroDot", -0.0, parsed["negZeroDot"])
    assertSameTypeAndValue("smallFloat", 0.2, parsed["smallFloat"])
    assertSameTypeAndValue("negFloat", -0.0123456789, parsed["negFloat"])
    assertSameTypeAndValue("pi", 3.141592653589793, parsed["pi"])
    assertSameTypeAndValue("wholeDot", 1.0, parsed["wholeDot"])
    assertSameTypeAndValue("dotExpPos", 150.0, parsed["dotExpPos"])
    assertSameTypeAndValue("dotExpNeg", 1.5e-5, parsed["dotExpNeg"])
    assertSameTypeAndValue("dotExpZero", 1.0, parsed["dotExpZero"])
    assertSameTypeAndValue("largeDot", 12345678901234567890.5, parsed["largeDot"])
    assertSameTypeAndValue("dotOverflow", Double.POSITIVE_INFINITY, parsed["dotOverflow"])
    assertSameTypeAndValue("negDotOverflow", Double.NEGATIVE_INFINITY, parsed["negDotOverflow"])
    assertSameTypeAndValue("dotUnderflow", 0.0, parsed["dotUnderflow"])
    assertSameTypeAndValue("expInt", 100000, parsed["expInt"])
    assertSameTypeAndValue("expLong", 1_000_000_000_000L, parsed["expLong"])
    assertSameTypeAndValue("expFrac", 1e-5, parsed["expFrac"])
    assertSameTypeAndValue("expOverflow", Double.POSITIVE_INFINITY, parsed["expOverflow"])
    assertSameTypeAndValue("nan", Double.NaN, parsed["nan"])
    assertSameTypeAndValue("inf", Double.POSITIVE_INFINITY, parsed["inf"])
    assertSameTypeAndValue("negInf", Double.NEGATIVE_INFINITY, parsed["negInf"])
    assertSameTypeAndValue("strInt", "42", parsed["strInt"])
    assertSameTypeAndValue("strFloat", "3.14", parsed["strFloat"])
  }

  @Test
  fun testJsonStringToMap_emptyAndOrderedCollections() {
    val parsed =
      Common.jsonStringToMap("""{"emptyArr":[],"emptyObj":{},"orderedObj":{"b":1,"a":2.0}}""")

    @Suppress("UNCHECKED_CAST") val emptyArr = parsed["emptyArr"] as MutableList<Any?>
    assertEquals(emptyList<Any?>(), emptyArr)
    emptyArr.add("mutated")
    assertEquals(listOf<Any?>("mutated"), emptyArr)

    @Suppress("UNCHECKED_CAST") val emptyObj = parsed["emptyObj"] as MutableMap<String, Any?>
    assertEquals(emptyMap<String, Any?>(), emptyObj)
    emptyObj["added"] = 1
    assertEquals(1, emptyObj["added"])

    @Suppress("UNCHECKED_CAST") val ordered = parsed["orderedObj"] as MutableMap<String, Any?>
    assertEquals(listOf("b", "a"), ordered.keys.toList())
    assertSameTypeAndValue("ordered.b", 1, ordered["b"])
    assertSameTypeAndValue("ordered.a", 2.0, ordered["a"])
    ordered["c"] = 3
    assertEquals(3, ordered["c"])
  }

  @Test
  fun testJsonStringToMap_nestedArrayElementTypesAndMutability() {
    val parsed =
      Common.jsonStringToMap(
        """{"embeddings":[{"values":[0.1,-0.2,3,1e5,null,[2.5],{"k":-0.5}]}]}"""
      )

    @Suppress("UNCHECKED_CAST") val embeddings = parsed["embeddings"] as MutableList<Any?>
    assertEquals(1, embeddings.size)
    @Suppress("UNCHECKED_CAST") val embedding = embeddings[0] as MutableMap<String, Any?>
    @Suppress("UNCHECKED_CAST") val values = embedding["values"] as MutableList<Any?>
    assertEquals(7, values.size)

    assertSameTypeAndValue("values[0]", 0.1, values[0])
    assertSameTypeAndValue("values[1]", -0.2, values[1])
    assertSameTypeAndValue("values[2]", 3, values[2])
    assertSameTypeAndValue("values[3]", 100000, values[3])
    assertSameTypeAndValue("values[4]", null, values[4])

    @Suppress("UNCHECKED_CAST") val nestedList = values[5] as MutableList<Any?>
    assertEquals(1, nestedList.size)
    assertSameTypeAndValue("values[5][0]", 2.5, nestedList[0])

    @Suppress("UNCHECKED_CAST") val nestedMap = values[6] as MutableMap<String, Any?>
    assertSameTypeAndValue("values[6].k", -0.5, nestedMap["k"])

    values.add(4)
    assertEquals(8, values.size)
    assertSameTypeAndValue("values[7]", 4, values[7])
    nestedList.add(3.5)
    assertEquals(2, nestedList.size)
    nestedMap["extra"] = "ok"
    assertEquals("ok", nestedMap["extra"])
    embedding["added"] = true
    assertEquals(true, embedding["added"])
    embeddings.add(mutableMapOf("values" to mutableListOf<Any?>()))
    assertEquals(2, embeddings.size)
  }

  @Test
  fun testHasLeadingDecimal() {
    val fastPathTokens = listOf("0.5", "-0.5", "1.", ".5", "-.5", ".")
    for (token in fastPathTokens) {
      assertTrue(Common.hasLeadingDecimal(token), "expected fast path for '$token'")
    }

    val fallbackTokens =
      listOf("", "-", "1", "1e5", "10e-1", "+1.5", " 1.5", "0x1.8p1", "1,2.3", "NaN", "true")
    for (token in fallbackTokens) {
      assertFalse(Common.hasLeadingDecimal(token), "expected fallback for '$token'")
    }
  }

  @Test
  fun testDataClassToMap_unquotedDecimalEdgeCasesMatchFallback() {
    val tokens =
      listOf(
        "1.",
        ".5",
        "1.5e3",
        "1.0f",
        "1.0d",
        "0x1.8p1",
        "1.2.3",
        "-.5",
        "+1.5",
        "1.5 ",
        "1.0E400",
        "1,2.3",
        "1 2.3",
        "1}2.3",
        "1e2,3.4",
        ".",
        "-.",
        "-1.",
        "1.e5",
        "1.5e",
        "1.5,2",
        "1.5}",
        "1e5",
        "10e-1",
        "1e-5",
        "${Int.MAX_VALUE.toLong() + 1L}",
        "${Int.MIN_VALUE.toLong() - 1L}",
        "${Long.MAX_VALUE}",
        "99999999999999999999999",
        "NaN",
        "Infinity",
      )
    for (raw in tokens) {
      @Suppress("OPT_IN_USAGE") val literal = JsonUnquotedLiteral(raw)
      val expected: Any =
        literal.booleanOrNull
          ?: literal.intOrNull
          ?: literal.longOrNull
          ?: literal.doubleOrNull
          ?: literal.content
      val actual = Common.dataClassToMap(mapOf("v" to literal))["v"]
      assertSameTypeAndValue("unquoted($raw)", expected, actual)
    }
  }
}
