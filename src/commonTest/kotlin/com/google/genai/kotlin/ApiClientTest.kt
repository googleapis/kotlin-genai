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

import com.google.auth.oauth2.AccessToken
import com.google.auth.oauth2.GoogleCredentials
import com.google.genai.kotlin.types.HttpOptions
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.websocket.WebSocketException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Test

class ApiClientTest {

  @Serializable data class DummyRequest(val message: String)

  private fun createMockEngine(
    responseContent: String = "{}",
    status: HttpStatusCode = HttpStatusCode.OK,
    handler: ((HttpRequestData) -> Unit)? = null,
  ): MockEngine {
    return MockEngine { request ->
      handler?.invoke(request)
      respond(
        content = responseContent,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
      )
    }
  }

  @Test
  fun testRequest_withApiKey_addsHeader() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "test/path")
    }

    assertNotNull(capturedRequest)
    assertEquals("test-api-key", capturedRequest!!.headers["x-goog-api-key"])
  }

  @Test
  fun testRequest_withCredentials_addsBearerToken() = runTest {
    val mockCredentials = GoogleCredentials.create(AccessToken("test-token", null))

    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(credentials = mockCredentials, engine = engine).use { client ->
      client.request("GET", "test/path")
    }

    assertNotNull(capturedRequest)
    assertEquals("Bearer test-token", capturedRequest!!.headers["Authorization"])
  }

  @Test
  fun testRequest_gemini_constructsCorrectUrl() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "models/test-model")
    }

    assertNotNull(capturedRequest)
    assertEquals("generativelanguage.googleapis.com", capturedRequest!!.url.host)
    assertEquals(
      "/${GOOGLE_AI_API_DEFAULT_VERSION}/models/test-model",
      capturedRequest!!.url.encodedPath,
    )
    assertEquals("https", capturedRequest!!.url.protocol.name)
  }

  @Test
  fun testRequest_enterprise_constructsCorrectUrl() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        project = "test-project",
        location = "us-central1",
        enterprise = true,
        engine = engine,
      )
      .use { client -> client.request("POST", "publishers/google/models/test-model:predict") }

    assertNotNull(capturedRequest)
    assertEquals("us-central1-aiplatform.googleapis.com", capturedRequest!!.url.host)
    assertEquals(
      "/v1beta1/projects/test-project/locations/us-central1/publishers/google/models/test-model:predict",
      capturedRequest!!.url.encodedPath,
    )
    assertEquals("https", capturedRequest!!.url.protocol.name)
  }

  @Test
  fun testRequest_enterpriseWithApiKeyAndProjectLocation_constructsCorrectUrl() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        apiKey = "test-api-key",
        project = "test-project",
        location = "us-central1",
        enterprise = true,
        engine = engine,
      )
      .use { client -> client.request("POST", "publishers/google/models/test-model:predict") }

    assertNotNull(capturedRequest)
    assertEquals("us-central1-aiplatform.googleapis.com", capturedRequest!!.url.host)
    assertEquals(
      "/v1beta1/projects/test-project/locations/us-central1/publishers/google/models/test-model:predict",
      capturedRequest!!.url.encodedPath,
    )
    assertEquals("test-api-key", capturedRequest!!.headers["x-goog-api-key"])
    assertEquals("https", capturedRequest!!.url.protocol.name)
  }

  @Test
  fun testRequest_sendsCorrectBody() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    val jsonBody = buildJsonObject { put("message", "hello") }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("POST", "test/path", jsonBody)
    }

    assertNotNull(capturedRequest)
    assertEquals(HttpMethod.Post, capturedRequest!!.method)

    val actualBody = capturedRequest!!.body as TextContent
    assertEquals("application/json", actualBody.contentType.toString())
    assertEquals("""{"message":"hello"}""", actualBody.text)
  }

  @Test
  fun testRequestStream_yieldsLinesSuccessfully() = runTest {
    val mockStreamResponse = "data: chunk 1\n\ndata: chunk 2\n\ndata: chunk 3\n\n"

    val engine = MockEngine {
      respond(
        content = ByteReadChannel(mockStreamResponse),
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
      )
    }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      // toList() collects the Flow<String> into a List<String>
      val results = client.requestStream("GET", "test/stream").toList()

      assertEquals(3, results.size)
      assertEquals("chunk 1", results[0])
      assertEquals("chunk 2", results[1])
      assertEquals("chunk 3", results[2])
    }
  }

  @Test
  fun testRequestStream_accumulatesMultilineData() = runTest {
    val mockStreamResponse = "data: line 1\ndata: line 2\n\ndata: line 3\n\n"

    val engine = MockEngine {
      respond(
        content = ByteReadChannel(mockStreamResponse),
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
      )
    }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      val results = client.requestStream("GET", "test/stream").toList()

      assertEquals(2, results.size)
      assertEquals("line 1\nline 2", results[0])
      assertEquals("line 3", results[1])
    }
  }

  @Test
  fun testRequestStream_withBody_sendsCorrectRequest() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = MockEngine { request ->
      capturedRequest = request
      respond(
        content = ByteReadChannel("response line"),
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
      )
    }

    val jsonBody = buildJsonObject { put("prompt", "stream this") }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.requestStream("POST", "test/stream", jsonBody).toList()
    }

    assertNotNull(capturedRequest)
    assertEquals(HttpMethod.Post, capturedRequest!!.method)

    val actualBody = capturedRequest!!.body as TextContent
    assertEquals("application/json", actualBody.contentType.toString())
    assertEquals("""{"prompt":"stream this"}""", actualBody.text)
  }

  @Test
  fun testRequestStream_throwsClientException() = runTest {
    val errorJson =
      """
      {
        "error": {
          "code": 400,
          "message": "Invalid argument",
          "status": "INVALID_ARGUMENT"
        }
      }
      """
        .trimIndent()

    val engine = MockEngine {
      respond(
        content = ByteReadChannel(errorJson),
        status = HttpStatusCode.BadRequest,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
      )
    }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      val exception =
        assertFailsWith<ClientException> { client.requestStream("GET", "test/stream").toList() }
      assertEquals(400, exception.code)
      assertEquals("INVALID_ARGUMENT", exception.status)
      assertEquals("400 INVALID_ARGUMENT: Invalid argument", exception.message)
    }
  }

  @Test
  fun testRequest_withClientHttpOptions_overridesDefaults() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val httpOptions = HttpOptions(baseUrl = "https://custom.api.com", apiVersion = "v2")

    ApiClient(apiKey = "test-api-key", httpOptions = httpOptions, engine = engine).use { client ->
      client.request("GET", "test/path")
    }

    assertNotNull(capturedRequest)
    assertEquals("custom.api.com", capturedRequest!!.url.host)
    assertEquals("/v2/test/path", capturedRequest!!.url.encodedPath)
  }

  @Test
  fun testRequest_withRequestHttpOptions_overridesClientOptions() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val clientOptions = HttpOptions(baseUrl = "https://client.api.com", apiVersion = "v1")
    val requestOptions = HttpOptions(baseUrl = "https://request.api.com", apiVersion = "v2")

    ApiClient(apiKey = "test-api-key", httpOptions = clientOptions, engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    assertEquals("request.api.com", capturedRequest!!.url.host)
    assertEquals("/v2/test/path", capturedRequest!!.url.encodedPath)
  }

  @Test
  fun testRequest_geminiUploadPath_putsDefaultVersionInTemplate() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("POST", "upload/{api_version}/files")
    }

    assertNotNull(capturedRequest)
    assertEquals(
      "/upload/${GOOGLE_AI_API_DEFAULT_VERSION}/files",
      capturedRequest!!.url.encodedPath,
    )
  }

  @Test
  fun testRequest_geminiUploadPath_usesClientApiVersion() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        apiKey = "test-api-key",
        httpOptions = HttpOptions(apiVersion = "v1alpha"),
        engine = engine,
      )
      .use { client ->
        client.request(
          "POST",
          "upload/{api_version}/fileSearchStores/my-store:uploadToFileSearchStore",
        )
      }

    assertNotNull(capturedRequest)
    assertEquals(
      "/upload/v1alpha/fileSearchStores/my-store:uploadToFileSearchStore",
      capturedRequest!!.url.encodedPath,
    )
  }

  @Test
  fun testRequest_geminiUploadPath_usesRequestApiVersion() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        apiKey = "test-api-key",
        httpOptions = HttpOptions(apiVersion = "v1"),
        engine = engine,
      )
      .use { client ->
        client.request(
          "POST",
          "upload/{api_version}/files",
          httpOptions = HttpOptions(apiVersion = "v1alpha"),
        )
      }

    assertNotNull(capturedRequest)
    assertEquals("/upload/v1alpha/files", capturedRequest!!.url.encodedPath)
  }

  @Test
  fun testRequest_emptyApiVersion_omitsVersionFromUploadPath() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request(
        "POST",
        "upload/{api_version}/files",
        httpOptions = HttpOptions(apiVersion = ""),
      )
    }

    assertNotNull(capturedRequest)
    assertEquals("/upload/files", capturedRequest!!.url.encodedPath)
  }

  @Test
  fun testRequest_withTimeout_sendsServerTimeoutRoundedUpToSeconds() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = HttpOptions(timeout = 1500))
    }

    assertNotNull(capturedRequest)
    assertEquals("2", capturedRequest!!.headers["X-Server-Timeout"])
  }

  @Test
  fun testRequest_withoutTimeout_sendsNoServerTimeout() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "test/path")
    }

    assertNotNull(capturedRequest)
    assertNull(capturedRequest!!.headers["X-Server-Timeout"])
  }

  @Test
  fun testRequest_withHttpOptionsHeaders_mergesHeaders() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val clientOptions = HttpOptions(headers = mapOf("X-Client-Header" to "client-val"))
    val requestOptions = HttpOptions(headers = mapOf("X-Request-Header" to "request-val"))

    ApiClient(apiKey = "test-api-key", httpOptions = clientOptions, engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    assertEquals("client-val", capturedRequest!!.headers["X-Client-Header"])
    assertEquals("request-val", capturedRequest!!.headers["X-Request-Header"])
    assertEquals(apiClientHeader(), capturedRequest!!.headers["x-goog-api-client"])
    assertEquals(apiClientHeader(), capturedRequest!!.headers["User-Agent"])
  }

  @Test
  fun testRequest_withHttpOptionsHeaders_appendsSpecificHeaders() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val clientOptions = HttpOptions(headers = mapOf("x-goog-api-client" to "client-val"))
    val requestOptions = HttpOptions(headers = mapOf("x-goog-api-client" to "request-val"))

    ApiClient(apiKey = "test-api-key", httpOptions = clientOptions, engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    assertEquals(
      "${apiClientHeader()} client-val request-val",
      capturedRequest!!.headers["x-goog-api-client"],
    )
  }

  @Test
  fun testRequest_withUserAgentOption_appendsInsteadOfReplacing() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val clientOptions = HttpOptions(headers = mapOf("user-agent" to "client-val"))
    val requestOptions = HttpOptions(headers = mapOf("user-agent" to "request-val"))

    ApiClient(apiKey = "test-api-key", httpOptions = clientOptions, engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    // A caller-supplied User-Agent must not erase the SDK labels, or the traffic stops being
    // attributable to this SDK in usage analytics.
    assertEquals(
      "${apiClientHeader()} client-val request-val",
      capturedRequest!!.headers["User-Agent"],
    )
  }

  @Test
  fun testRequest_absoluteUrl_rewritesToABaseUrlThatOnlyLooksLikeAGoogleHost() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val httpOptions = HttpOptions(baseUrl = "https://my-googleapis.com")

    ApiClient(apiKey = "test-api-key", httpOptions = httpOptions, engine = engine).use { client ->
      client.request("GET", "https://generativelanguage.googleapis.com/v1beta/files/test-file")
    }

    assertNotNull(capturedRequest)
    assertEquals("my-googleapis.com", capturedRequest!!.url.host)
  }

  @Test
  fun testRequest_withEnterpriseMultiRegionalLocation_usesRepBaseUrl() = runTest {
    for (location in listOf("us", "eu")) {
      var capturedRequest: HttpRequestData? = null
      val engine = createMockEngine { capturedRequest = it }

      ApiClient(project = "test-project", location = location, enterprise = true, engine = engine)
        .use { client -> client.request("GET", "publishers/google/models/test-model:predict") }

      assertNotNull(capturedRequest)
      assertEquals("aiplatform.$location.rep.googleapis.com", capturedRequest!!.url.host)
      assertEquals(
        "/v1beta1/projects/test-project/locations/$location/publishers/google/models/test-model:predict",
        capturedRequest!!.url.encodedPath,
      )
    }
  }

  @Test
  fun testRequest_defaultGeminiHeaders_usesCorrectHeaders() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "models/test-model")
    }

    assertNotNull(capturedRequest)
    val apiClient = capturedRequest!!.headers["x-goog-api-client"]
    assertNotNull(apiClient)
    assertEquals(apiClient, capturedRequest!!.headers["User-Agent"])
    assertTrue(apiClient.startsWith("google-genai-sdk/$SDK_VERSION "))
    assertTrue(apiClient.contains(" gl-kotlin/"))
    assertTrue(
      apiClient.indexOf(" gl-kotlin/") < apiClient.indexOf(" ${platformLabel()}"),
      "gl-kotlin must precede the platform label: usage analytics attributes the language to the " +
        "first recognised token, so putting gl-java first reports Kotlin traffic as Java",
    )
  }

  @Test
  fun testRequest_enterprise_defaultGlobalUrl() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(project = "test-project", location = "global", enterprise = true, engine = engine)
      .use { client -> client.request("GET", "publishers/google/models/test-model:predict") }

    assertNotNull(capturedRequest)
    assertEquals("aiplatform.googleapis.com", capturedRequest!!.url.host)
    // The path starts with "/" so split("/")[1] is "v1beta1"
    assertEquals("v1beta1", capturedRequest!!.url.encodedPath.split("/")[1])
  }

  @Test
  fun testRequest_enterprise_defaultNullLocationUsesGlobalUrl() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(project = "test-project", location = null, enterprise = true, engine = engine).use {
      client ->
      client.request("GET", "publishers/google/models/test-model:predict")
    }

    assertNotNull(capturedRequest)
    assertEquals("aiplatform.googleapis.com", capturedRequest!!.url.host)
    assertEquals("v1beta1", capturedRequest!!.url.encodedPath.split("/")[1])
  }

  @Test
  fun testRequest_preventsDuplicateHeaderValues() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val requestOptions = HttpOptions(headers = mapOf("Test-Name" to "test-name-val"))

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    val headerValues = capturedRequest!!.headers.getAll("Test-Name")
    assertEquals(1, headerValues?.size ?: 0)
    assertEquals("test-name-val", headerValues?.firstOrNull())
  }

  @Test
  fun testRequest_withCallerApiKeyHeader_sendsSingleApiKeyHeader() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val requestOptions = HttpOptions(headers = mapOf("x-goog-api-key" to "caller-api-key"))

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    assertEquals(listOf("test-api-key"), capturedRequest!!.headers.getAll("x-goog-api-key"))
  }

  @Test
  fun testRequest_withCallerAuthorizationHeader_sendsSingleAuthorizationHeader() = runTest {
    val mockCredentials =
      GoogleCredentials.create(AccessToken("test-token", null))
        .toBuilder()
        .setQuotaProjectId("sdk-quota-project")
        .build()

    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }
    val requestOptions =
      HttpOptions(
        headers =
          mapOf(
            "Authorization" to "Bearer caller-token",
            "x-goog-user-project" to "caller-quota-project",
          )
      )

    ApiClient(credentials = mockCredentials, engine = engine).use { client ->
      client.request("GET", "test/path", httpOptions = requestOptions)
    }

    assertNotNull(capturedRequest)
    assertEquals(listOf("Bearer test-token"), capturedRequest!!.headers.getAll("Authorization"))
    assertEquals(
      listOf("sdk-quota-project"),
      capturedRequest!!.headers.getAll("x-goog-user-project"),
    )
  }

  @Test
  fun testRequest_withRequestHttpOptions_appliesTimeout() = runTest {
    val engine = MockEngine { _ ->
      kotlinx.coroutines.delay(1000)
      respond("ok")
    }

    val requestOptions = HttpOptions(timeout = 100)

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      assertFailsWith<io.ktor.client.plugins.HttpRequestTimeoutException> {
        client.request("GET", "test/path", httpOptions = requestOptions)
      }
    }
  }

  @Test
  fun testRequest_withByteArrayBody_sendsCorrectData() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    val testBody = "hello world".encodeToByteArray()

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.request("POST", "test/path", body = testBody)
    }

    assertNotNull(capturedRequest)
    assertEquals(HttpMethod.Post, capturedRequest!!.method)
    val body = capturedRequest!!.body
    assert(body is io.ktor.http.content.ByteArrayContent)
  }

  @Test
  fun testRequestChannel_returnsApiResponse() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "test-api-key", engine = engine).use { client ->
      client.requestChannel("GET", "test/path")
    }

    assertNotNull(capturedRequest)
    assertEquals(HttpMethod.Get, capturedRequest!!.method)
  }

  @Test
  fun testRequest_withAuthToken_throwsException() = runTest {
    ApiClient(apiKey = "auth_tokens/test-token-123").use { client ->
      val exception =
        assertFailsWith<IllegalArgumentException> { client.request("GET", "test/path") }
      assertTrue(exception.message!!.contains("only supported by the Live API"))
    }
  }

  @Test
  fun testOpenWebSocketSession_withAuthToken_enterprise_throwsException() = runTest {
    ApiClient(
        apiKey = "auth_tokens/test-token-123",
        project = "test-project",
        location = "us-central1",
        enterprise = true,
      )
      .use { client ->
        val exception =
          assertFailsWith<IllegalArgumentException> {
            client.openWebSocketSession(HttpOptions(apiVersion = "v1alpha"))
          }
        assertTrue(exception.message!!.contains("not Gemini Enterprise"))
      }
  }

  @Test
  fun testBuildWebSocketUrl_defaultEndpoints() {
    ApiClient(apiKey = "test-api-key").use { client ->
      assertEquals(
        "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.${GOOGLE_AI_API_DEFAULT_VERSION}.GenerativeService.BidiGenerateContent",
        client.buildWebSocketUrl(),
      )
    }

    ApiClient(apiKey = "auth_tokens/test-token").use { client ->
      assertEquals(
        "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1alpha.GenerativeService.BidiGenerateContentConstrained",
        client.buildWebSocketUrl(HttpOptions(apiVersion = "v1alpha")),
      )
    }

    ApiClient(project = "test-project", location = "us-central1", enterprise = true).use { client ->
      assertEquals(
        "wss://us-central1-aiplatform.googleapis.com/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent",
        client.buildWebSocketUrl(),
      )
    }
  }

  @Test
  fun testBuildWebSocketUrl_preservesQueryStringAndPathPrefix() {
    val cases =
      listOf(
        "https://gateway.example.com?model=gemini-3.8-live" to
          "wss://gateway.example.com/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "https://gateway.example.com/?model=gemini-3.8-live" to
          "wss://gateway.example.com/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "https://gateway.example.com/proxy/?model=gemini-3.8-live&region=us" to
          "wss://gateway.example.com/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live&region=us",
        "http://127.0.0.1:1455/prefix?model=gemini-3.8-live" to
          "ws://127.0.0.1:1455/prefix/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "ws://localhost:8080/proxy?model=gemini-3.8-live" to
          "ws://localhost:8080/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "wss://gateway.example.com:8443/proxy/?model=gemini-3.8-live" to
          "wss://gateway.example.com:8443/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "HTTPS://gateway.example.com?model=gemini-3.8-live" to
          "wss://gateway.example.com/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "  https://gateway.example.com?model=gemini-3.8-live  " to
          "wss://gateway.example.com/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "http://[::1]:8080/proxy?model=gemini-3.8-live" to
          "ws://[::1]:8080/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
        "https://gateway.example.com/proxy?model=gemini-3.8-live#frag" to
          "wss://gateway.example.com/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent?model=gemini-3.8-live",
      )

    for ((baseUrl, expected) in cases) {
      ApiClient(
          apiKey = "test-api-key",
          enterprise = true,
          httpOptions = HttpOptions(baseUrl = baseUrl),
        )
        .use { client -> assertEquals(expected, client.buildWebSocketUrl(), "baseUrl=$baseUrl") }
    }
  }

  @Test
  fun testBuildWebSocketUrl_perCallHttpOptionsOverridesBaseUrlWithQuery() {
    ApiClient(apiKey = "test-api-key").use { client ->
      val wsUrl =
        client.buildWebSocketUrl(
          HttpOptions(
            baseUrl = "https://gateway.example.com/live?model=gemini-3.8-live",
            apiVersion = "v1beta",
          )
        )
      assertEquals(
        "wss://gateway.example.com/live/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?model=gemini-3.8-live",
        wsUrl,
      )
    }
  }

  @Test
  fun testBuildWebSocketUrl_invalidBaseUrl_throwsIllegalArgumentException() {
    val invalidUrls =
      listOf(
        "aiplatform.googleapis.com:443",
        "gateway.example.com/live",
        "ftp://gateway.example.com",
        "https:///missing-host",
        "https://:8080/missing-host",
        "https://?model=gemini-3.8-live",
        "https://\\foo",
        "https://[]",
        "https://[]:8080",
        "https://[::1]junk",
        "https://gateway.example.com:notaport",
        "https://gateway.example.com/live?sig=%zz",
      )

    for (invalidUrl in invalidUrls) {
      ApiClient(apiKey = "test-api-key", httpOptions = HttpOptions(baseUrl = invalidUrl)).use {
        client ->
        assertFailsWith<IllegalArgumentException>("invalidUrl=$invalidUrl") {
          client.buildWebSocketUrl()
        }
      }
    }
  }

  @Test
  fun testBuildWebSocketUrl_invalidBaseUrl_redactsSensitiveUrlParts() {
    val sensitiveInvalidUrls =
      listOf(
        "secret-user:secret-pass@gateway.example.com/live?token=secret-token&next=https://other#secret-frag",
        "ftp://secret-user:secret-pass@gateway.example.com/live?token=secret-token#secret-frag",
        "https://secret-user:secret-pass@?token=secret-token#secret-frag",
        "https://secret-user:secret-pass@gateway.example.com:notaport/live?token=secret-token#secret-frag",
        "https://secret-user:secret-pass@gateway.example.com/live?token=secret-token%zz#secret-frag",
      )

    for (invalidUrl in sensitiveInvalidUrls) {
      ApiClient(apiKey = "test-api-key", httpOptions = HttpOptions(baseUrl = invalidUrl)).use {
        client ->
        val exception =
          assertFailsWith<IllegalArgumentException>("invalidUrl=$invalidUrl") {
            client.buildWebSocketUrl()
          }
        val message = exception.message.orEmpty()
        assertNull(exception.cause, "Unexpected cause for $invalidUrl")
        assertFalse(message.contains("secret-user"), "Leaked userinfo in: $message")
        assertFalse(message.contains("secret-pass"), "Leaked password in: $message")
        assertFalse(message.contains("secret-token"), "Leaked query in: $message")
        assertFalse(message.contains("secret-frag"), "Leaked fragment in: $message")
      }
    }
  }

  @Test
  fun testOpenWebSocketSession_sendsPreservedQueryStringAndCustomHeaders() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        apiKey = "test-api-key",
        enterprise = true,
        httpOptions =
          HttpOptions(
            baseUrl = "https://gateway.example.com/proxy?model=gemini-3.8-live",
            headers = mapOf("X-Gateway-Token" to "gw-secret"),
          ),
        engine = engine,
      )
      .use { client ->
        assertFailsWith<WebSocketException> {
          client.openWebSocketSession(
            HttpOptions(headers = mapOf("X-Session-Header" to "session-val"))
          )
        }
      }

    assertNotNull(capturedRequest)
    assertEquals("wss", capturedRequest!!.url.protocol.name)
    assertEquals("gateway.example.com", capturedRequest!!.url.host)
    assertEquals(
      "/proxy/ws/google.cloud.aiplatform.v1beta1.LlmBidiService/BidiGenerateContent",
      capturedRequest!!.url.encodedPath,
    )
    assertEquals("gemini-3.8-live", capturedRequest!!.url.parameters["model"])
    assertEquals("gw-secret", capturedRequest!!.headers["X-Gateway-Token"])
    assertEquals("session-val", capturedRequest!!.headers["X-Session-Header"])
    assertEquals("test-api-key", capturedRequest!!.headers["x-goog-api-key"])
  }

  @Test
  fun testOpenWebSocketSession_withAuthToken_sendsTokenAuthorizationHeader() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(apiKey = "auth_tokens/test-token", engine = engine).use { client ->
      assertFailsWith<WebSocketException> {
        client.openWebSocketSession(HttpOptions(apiVersion = "v1alpha"))
      }
    }

    assertNotNull(capturedRequest)
    assertEquals(
      "/ws/google.ai.generativelanguage.v1alpha.GenerativeService.BidiGenerateContentConstrained",
      capturedRequest!!.url.encodedPath,
    )
    assertEquals("Token auth_tokens/test-token", capturedRequest!!.headers["Authorization"])
    assertEquals(null, capturedRequest!!.headers["x-goog-api-key"])
  }

  @Test
  fun testBuildWebSocketUrl_gatewayMode_usesFullUrlWithoutStandardPath() {
    val cases =
      listOf(
        "https://gateway.example.com/live?model=gemini-3.8-live" to
          "wss://gateway.example.com/live?model=gemini-3.8-live",
        "http://localhost:8080/live?model=gemini-3.8-live" to
          "ws://localhost:8080/live?model=gemini-3.8-live",
        "ws://localhost:8080/live?model=gemini-3.8-live" to
          "ws://localhost:8080/live?model=gemini-3.8-live",
        "wss://gateway.example.com:8443/custom/path?model=gemini-3.8-live&foo=bar" to
          "wss://gateway.example.com:8443/custom/path?model=gemini-3.8-live&foo=bar",
        "https://gateway.example.com/live?model=gemini-3.8-live#frag" to
          "wss://gateway.example.com/live?model=gemini-3.8-live",
      )

    for ((baseUrl, expected) in cases) {
      ApiClient(
          enterprise = true,
          httpOptions = HttpOptions(baseUrl = baseUrl),
          isGatewayMode = true,
        )
        .use { client -> assertEquals(expected, client.buildWebSocketUrl(), "baseUrl=$baseUrl") }
    }

    // Per-call LiveConnectConfig.httpOptions.baseUrl overrides the client baseUrl in gateway mode.
    ApiClient(
        enterprise = true,
        httpOptions = HttpOptions(baseUrl = "https://gateway.example.com"),
        isGatewayMode = true,
      )
      .use { client ->
        assertEquals(
          "wss://gateway.example.com/live?model=gemini-3.8-live",
          client.buildWebSocketUrl(
            HttpOptions(baseUrl = "https://gateway.example.com/live?model=gemini-3.8-live")
          ),
        )
      }
  }

  @Test
  fun testOpenWebSocketSession_gatewayMode_sendsFullUrlAndCustomAuthHeaders() = runTest {
    var capturedRequest: HttpRequestData? = null
    val engine = createMockEngine { capturedRequest = it }

    ApiClient(
        enterprise = true,
        httpOptions =
          HttpOptions(
            baseUrl = "https://gateway.example.com/live?model=gemini-3.8-live",
            headers =
              mapOf("Authorization" to "Bearer gateway-token", "X-Custom-Header" to "custom-val"),
          ),
        engine = engine,
        isGatewayMode = true,
      )
      .use { client -> assertFailsWith<WebSocketException> { client.openWebSocketSession() } }

    assertNotNull(capturedRequest)
    assertEquals("wss", capturedRequest!!.url.protocol.name)
    assertEquals("gateway.example.com", capturedRequest!!.url.host)
    assertEquals("/live", capturedRequest!!.url.encodedPath)
    assertEquals("gemini-3.8-live", capturedRequest!!.url.parameters["model"])
    assertEquals("Bearer gateway-token", capturedRequest!!.headers["Authorization"])
    assertEquals("custom-val", capturedRequest!!.headers["X-Custom-Header"])
    assertNull(capturedRequest!!.headers["x-goog-api-key"])
  }

  @Test
  fun testIsGoogleApisHost_handlesCaseAndTrailingDot() {
    assertTrue(isGoogleApisHost(Url("https://googleapis.com")))
    assertTrue(isGoogleApisHost(Url("https://aiplatform.googleapis.com")))
    assertTrue(isGoogleApisHost(Url("https://AIPLATFORM.GOOGLEAPIS.COM")))
    assertTrue(isGoogleApisHost(Url("https://aiplatform.googleapis.com.")))
    assertFalse(isGoogleApisHost(Url("https://my-googleapis.com")))
    assertFalse(isGoogleApisHost(Url("https://gateway.example.com")))
  }
}
