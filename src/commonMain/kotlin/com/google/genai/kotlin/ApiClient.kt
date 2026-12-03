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

import com.google.genai.kotlin.types.HttpOptions
import com.google.genai.kotlin.types.HttpRetryOptions
import com.google.genai.kotlin.types.ProxyOptions
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.timeout
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.URLBuilder
import io.ktor.http.URLDecodeException
import io.ktor.http.URLParserException
import io.ktor.http.Url
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.contentType
import io.ktor.utils.io.errors.IOException
import io.ktor.utils.io.readUTF8Line
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal const val SDK_VERSION = "2.4.0" // {x-version-update:google-genai-kotlin:released}

/**
 * Returns the usage-tracking labels sent in both `x-goog-api-client` and `user-agent`, in the form
 * `google-genai-sdk/0.4.0 gl-kotlin/1.9.22 genai-kotlin/17.0.1`.
 *
 * Usage analytics keys off these labels, so the text and their order are load-bearing; see
 * `GEMINI.md`.
 */
internal fun apiClientHeader(): String =
  "google-genai-sdk/$SDK_VERSION gl-kotlin/${KotlinVersion.CURRENT} ${platformLabel()}"

internal const val GOOGLE_AI_API_DEFAULT_VERSION = "v1"

private const val API_VERSION_PLACEHOLDER = "{api_version}"

/**
 * Substitutes `{api_version}` in a path template such as `upload/{api_version}/files`. When
 * [apiVersion] is empty, omits the placeholder segment without leaving a double slash.
 */
internal fun resolveApiVersionInPath(path: String, apiVersion: String): String {
  if (apiVersion.isNotEmpty()) {
    return path.replace(API_VERSION_PLACEHOLDER, apiVersion)
  }
  return path
    .replace("$API_VERSION_PLACEHOLDER/", "")
    .replace("/$API_VERSION_PLACEHOLDER", "")
    .replace(API_VERSION_PLACEHOLDER, "")
}

/** Internal HTTP client wrapper for the Gen AI APIs. */
internal class ApiClient(
  internal val apiKey: String? = null,
  internal val project: String? = null,
  internal val location: String? = null,
  internal val credentials: GoogleCredentials? = null,
  internal val enterprise: Boolean = false,
  internal val httpOptions: HttpOptions? = null,
  engine: HttpClientEngine? = null,
  proxyOptions: ProxyOptions? = null,
) : AutoCloseable {

  // Ktor does not take ownership of an engine handed to HttpClient(engine), so closing the clients
  // leaves it running -- and OkHttp's dispatcher threads are non-daemon, holding the JVM open for
  // their 60s idle timeout. We close the engine ourselves, but only the one we created: an engine
  // passed in belongs to the caller and may outlive this client.
  private val ownsEngine = engine == null

  internal val httpEngine: HttpClientEngine = engine ?: getDefaultEngine(proxyOptions)

  @Suppress("OPT_IN_USAGE")
  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = false
    explicitNulls = false
    prettyPrint = false
  }
  private val clientHttpOptions: HttpOptions = run {
    val defaultBaseUrl =
      if (enterprise) {
        when (location) {
          null,
          "global" -> "https://aiplatform.googleapis.com"
          in MULTI_REGIONAL_LOCATIONS -> "https://aiplatform.$location.rep.googleapis.com"
          else -> "https://$location-aiplatform.googleapis.com"
        }
      } else {
        "https://generativelanguage.googleapis.com"
      }
    val defaultApiVersion = if (enterprise) "v1beta1" else GOOGLE_AI_API_DEFAULT_VERSION
    val trackingLabels = apiClientHeader()
    val defaultHeaders =
      mapOf("x-goog-api-client" to trackingLabels, "user-agent" to trackingLabels)

    val base =
      HttpOptions(
        baseUrl = defaultBaseUrl,
        apiVersion = defaultApiVersion,
        headers = defaultHeaders,
      )

    base.merge(httpOptions)
  }

  private val client =
    HttpClient(httpEngine) {
      defaultRequest { contentType(ContentType.Application.Json) }
      install(HttpTimeout) {
        requestTimeoutMillis = Long.MAX_VALUE
        connectTimeoutMillis = Long.MAX_VALUE
        socketTimeoutMillis = Long.MAX_VALUE
      }
    }

  private val webSocketClient =
    HttpClient(httpEngine) {
      install(WebSockets)
      install(HttpTimeout) {
        requestTimeoutMillis = Long.MAX_VALUE
        connectTimeoutMillis = Long.MAX_VALUE
        socketTimeoutMillis = Long.MAX_VALUE
      }
    }

  /** The core request method. */
  suspend fun request(
    method: String,
    path: String,
    body: JsonObject? = null,
    httpOptions: HttpOptions? = null,
  ): ApiResponse {
    val response =
      sendWithRetry(clientHttpOptions.merge(httpOptions).retryOptions) {
        client.request { buildRequest(method, path, body, httpOptions) }
      }
    return ApiResponse(response)
  }

  /**
   * Executes a request with a ByteArray body and returns the response as an ApiResponse.
   *
   * @param method The HTTP method (e.g., "POST").
   * @param path The URL path.
   * @param body The request body as a ByteArray.
   * @param httpOptions Custom HTTP options for this request.
   * @return The ApiResponse.
   */
  suspend fun request(
    method: String,
    path: String,
    body: ByteArray,
    httpOptions: HttpOptions? = null,
  ): ApiResponse {
    val response =
      sendWithRetry(clientHttpOptions.merge(httpOptions).retryOptions) {
        client.request { buildRequest(method, path, body, httpOptions) }
      }
    return ApiResponse(response)
  }

  /**
   * Executes a request without a body and returns the response as an ApiResponse.
   *
   * @param method The HTTP method (e.g., "GET").
   * @param path The URL path.
   * @param httpOptions Custom HTTP options for this request.
   * @return The ApiResponse.
   */
  suspend fun requestChannel(
    method: String,
    path: String,
    httpOptions: HttpOptions? = null,
  ): ApiResponse {
    val response =
      sendWithRetry(clientHttpOptions.merge(httpOptions).retryOptions) {
        client.prepareRequest { buildRequest(method, path, null, httpOptions) }.execute()
      }
    return ApiResponse(response)
  }

  /**
   * Executes a streaming request and returns the response as a [Flow] of lines.
   *
   * Throws [GenAiApiException] (or its subclasses) if the HTTP status code indicates an error (>=
   * 300).
   *
   * @param method The HTTP method (e.g., "POST").
   * @param path The URL path.
   * @param body The request body as a [JsonObject].
   * @param httpOptions Custom HTTP options for this request.
   * @return A [Flow] of strings, where each string represents a line from the response stream.
   */
  fun requestStream(
    method: String,
    path: String,
    body: JsonObject? = null,
    httpOptions: HttpOptions? = null,
  ): Flow<String> = flow {
    val retryOptions = clientHttpOptions.merge(httpOptions).retryOptions
    val attempts = resolveRetryAttempts(retryOptions)
    val retryableCodes = resolveRetryableCodes(retryOptions)

    var attempt = 1
    while (true) {
      // Only the initial send is retried; a stream cannot be resent once it has emitted.
      var retryAfterBackoff = false
      var emitted = false
      try {
        client
          .prepareRequest { buildRequest(method, path, body, httpOptions) }
          .execute { httpResponse ->
            val status = httpResponse.status.value
            if (status >= 300) {
              if (attempt < attempts && status in retryableCodes) {
                retryAfterBackoff = true
                return@execute
              }
              val errorBody = httpResponse.bodyAsText()
              GenAiApiException.throwFromResponse(status, errorBody)
            }
            val channel = httpResponse.bodyAsChannel()
            val buffer = StringBuilder()
            while (true) {
              val line = channel.readUTF8Line() ?: break
              when {
                line.isEmpty() && buffer.isNotEmpty() -> {
                  val chunk = buffer.toString().trim()
                  throwIfErrorChunk(chunk)
                  emitted = true
                  emit(chunk)
                  buffer.clear()
                }
                line.startsWith("data:") -> {
                  buffer.append(line.removePrefix("data:").trim())
                  buffer.append("\n")
                }
              }
            }
          }
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        // Resending after the first emission would replay values the collector already saw.
        if (emitted || attempt >= attempts) {
          throw e
        }
        retryAfterBackoff = true
      }
      if (!retryAfterBackoff) {
        return@flow
      }
      delay(retryBackoffMillis(attempt, retryOptions!!))
      attempt++
    }
  }

  // The status line only describes the start of the response, so a failure partway through
  // generation arrives inside a 200 stream, where nothing else would catch it.
  private fun throwIfErrorChunk(chunk: String) {
    val error =
      try {
        Json.parseToJsonElement(chunk).jsonObject["error"]?.jsonObject
      } catch (_: IllegalArgumentException) {
        null
      } ?: return
    val code = error["code"]?.jsonPrimitive?.intOrNull ?: 500
    GenAiApiException.throwFromResponse(code, chunk)
  }

  /** Builds the request message for both unary and streaming requests. */
  private fun HttpRequestBuilder.buildRequest(
    method: String,
    path: String,
    body: JsonObject?,
    requestHttpOptions: HttpOptions? = null,
  ) {
    @Suppress("UNUSED_VARIABLE") val unused = buildRequestInternal(method, path, requestHttpOptions)
    if (body != null) {
      setBody(body.toString())
    }
  }

  private fun HttpRequestBuilder.buildRequest(
    method: String,
    path: String,
    body: ByteArray,
    requestHttpOptions: HttpOptions? = null,
  ) {
    val mergedOptions = buildRequestInternal(method, path, requestHttpOptions)
    val contentTypeVal = mergedOptions.headers?.get("Content-Type") ?: "application/octet-stream"
    setBody(ByteArrayContent(body, ContentType.parse(contentTypeVal)))
  }

  private fun HttpRequestBuilder.buildRequestInternal(
    method: String,
    path: String,
    requestHttpOptions: HttpOptions? = null,
  ): HttpOptions {
    this.method = HttpMethod.parse(method.uppercase())

    val (requestUrl, mergedOptions) = constructRequestUrl(method, path, requestHttpOptions)

    mergedOptions.timeout?.let { timeoutMs ->
      timeout { requestTimeoutMillis = timeoutMs.toLong() }
      // Set before the HttpOptions headers below, so a caller's own value replaces it.
      headers["X-Server-Timeout"] = ceil(timeoutMs / 1000.0).toInt().toString()
    }

    // Set Content-Type if explicitly passed in headers.
    mergedOptions.headers?.get("Content-Type")?.let { contentTypeVal ->
      contentType(ContentType.parse(contentTypeVal))
      header(HttpHeaders.ContentType, contentTypeVal)
    }

    url(requestUrl)

    // Headers from HttpOptions
    mergedOptions.headers?.forEach { (k, v) ->
      if (k != "Content-Type") {
        headers[k] = v
      }
    }

    // Auth
    if (apiKey != null) {
      if (apiKey.startsWith("auth_tokens/")) {
        throw IllegalArgumentException("Ephemeral tokens are only supported by the Live API.")
      }
      headers["x-goog-api-key"] = apiKey
    } else if (credentials != null) {
      credentials.applyToRequest(this)
    }

    return mergedOptions
  }

  /** Builds the WebSocket URL for a Live API session. */
  internal fun buildWebSocketUrl(httpOptions: HttpOptions? = null): String =
    buildWebSocketUrlFromMerged(clientHttpOptions.merge(httpOptions))

  /** Opens a WebSocket session for the Live API. */
  internal suspend fun openWebSocketSession(
    httpOptions: HttpOptions? = null
  ): DefaultClientWebSocketSession {
    val mergedOptions = clientHttpOptions.merge(httpOptions)
    val wsUrl = buildWebSocketUrlFromMerged(mergedOptions)

    return webSocketClient.webSocketSession(wsUrl) {
      mergedOptions.headers?.forEach { (k, v) ->
        if (k != "Content-Type") {
          headers[k] = v
        }
      }
      if (apiKey != null) {
        if (isEphemeralToken()) {
          headers["Authorization"] = "Token $apiKey"
        } else {
          headers["x-goog-api-key"] = apiKey
        }
      } else if (credentials != null) {
        credentials.applyToRequest(this)
      }
    }
  }

  private fun isEphemeralToken(): Boolean = apiKey != null && apiKey.startsWith("auth_tokens/")

  private fun buildWebSocketUrlFromMerged(mergedOptions: HttpOptions): String {
    val baseUrl = mergedOptions.baseUrl ?: throw IllegalStateException("baseUrl is required")
    val parsedBaseUrl = parseValidatedBaseUrl(baseUrl)

    val isEphemeralToken = isEphemeralToken()
    if (isEphemeralToken && enterprise) {
      throw IllegalArgumentException(
        "Ephemeral tokens are only supported in the Gemini Developer API, not Gemini Enterprise."
      )
    }

    val wsBaseUrl = normalizeWebSocketBaseUrl(baseUrl.trim(), parsedBaseUrl.protocol.name)
    val wsPath =
      if (enterprise) {
        val version = mergedOptions.apiVersion ?: "v1beta1"
        "ws/google.cloud.aiplatform.$version.LlmBidiService/BidiGenerateContent"
      } else {
        val version = mergedOptions.apiVersion ?: GOOGLE_AI_API_DEFAULT_VERSION
        if (isEphemeralToken && version != "v1alpha") {
          println("Warning: The SDK's ephemeral token support is in v1alpha only.")
        }
        val method =
          if (isEphemeralToken) "BidiGenerateContentConstrained" else "BidiGenerateContent"
        "ws/google.ai.generativelanguage.$version.GenerativeService.$method"
      }

    return appendWebSocketPath(wsBaseUrl, wsPath)
  }

  private fun constructRequestUrl(
    method: String,
    path: String,
    httpOptions: HttpOptions? = null,
  ): Pair<String, HttpOptions> {
    var resolvedPath = path
    val isAbsoluteUrl = resolvedPath.startsWith("http://") || resolvedPath.startsWith("https://")

    val mergedOptions = clientHttpOptions.merge(httpOptions)

    if (isAbsoluteUrl) {
      val builder = URLBuilder(resolvedPath)
      val baseUrlStr = mergedOptions.baseUrl
      if (baseUrlStr != null) {
        val baseUrl = Url(baseUrlStr)
        // Rewrite scheme, host, and port if baseUrl is custom (e.g. not googleapis.com or contains
        // localhost). The leading dot matters: without it a caller's own "my-googleapis.com"
        // reads as a Google host and their absolute URLs bypass the base URL they configured.
        val isCustomBaseUrl =
          !baseUrl.host.endsWith(".googleapis.com") ||
            baseUrl.host == "localhost" ||
            baseUrl.host == "127.0.0.1"
        if (isCustomBaseUrl) {
          builder.protocol = baseUrl.protocol
          builder.host = baseUrl.host
          builder.port = baseUrl.port
        }
      }
      return Pair(builder.build().toString(), mergedOptions)
    }

    val queryBaseModel =
      method.uppercase() == "GET" &&
        resolvedPath.startsWith("publishers/google/models") &&
        !resolvedPath.contains(":")
    if (
      enterprise &&
        project != null &&
        location != null &&
        !resolvedPath.startsWith("projects/") &&
        !queryBaseModel
    ) {
      resolvedPath = "projects/$project/locations/$location/$resolvedPath"
    }

    val baseUrl = mergedOptions.baseUrl ?: throw IllegalStateException("baseUrl is required")
    val cleanBaseUrl = baseUrl.removeSuffix("/")
    val apiVersion =
      mergedOptions.apiVersion ?: throw IllegalStateException("apiVersion is required")

    val requestUrl =
      if (API_VERSION_PLACEHOLDER in resolvedPath) {
        "$cleanBaseUrl/${resolveApiVersionInPath(resolvedPath, apiVersion)}"
      } else if (apiVersion.isEmpty()) {
        "$cleanBaseUrl/$resolvedPath"
      } else {
        "$cleanBaseUrl/$apiVersion/$resolvedPath"
      }

    return Pair(requestUrl, mergedOptions)
  }

  override fun close() {
    client.close()
    webSocketClient.close()
    if (ownsEngine) {
      httpEngine.close()
    }
  }
}

private val MULTI_REGIONAL_LOCATIONS = setOf("us", "eu")

private val SUPPORTED_BASE_URL_SCHEMES = setOf("http", "https", "ws", "wss")

/**
 * Parses [baseUrl] after checking that it carries an explicit `http`, `https`, `ws`, or `wss`
 * scheme and a non-empty host.
 */
internal fun parseValidatedBaseUrl(baseUrl: String): Url {
  val trimmed = baseUrl.trim()
  val redactedUrl = redactBaseUrlForError(trimmed)
  val schemeEnd = findValidSchemeEnd(trimmed)
  require(schemeEnd > 0) {
    "Invalid baseUrl '$redactedUrl': must include a scheme (http, https, ws, or wss)."
  }
  val scheme = trimmed.substring(0, schemeEnd).lowercase()
  require(scheme in SUPPORTED_BASE_URL_SCHEMES) {
    "Unsupported baseUrl scheme '$scheme' in '$redactedUrl': expected http, https, ws, or wss."
  }
  val authorityStart = schemeEnd + 3
  val authorityEnd =
    trimmed.indexOfAny(charArrayOf('/', '\\', '?', '#'), authorityStart).let {
      if (it == -1) trimmed.length else it
    }
  val authority = trimmed.substring(authorityStart, authorityEnd)
  val hostPort = authority.substringAfterLast('@')
  val hasHost =
    if (hostPort.startsWith("[")) {
      val closeBracket = hostPort.indexOf(']')
      closeBracket > 1 && (closeBracket == hostPort.lastIndex || hostPort[closeBracket + 1] == ':')
    } else {
      hostPort.substringBefore(':').isNotEmpty()
    }
  require(hasHost) { "Invalid baseUrl '$redactedUrl': host must not be empty." }

  val builder =
    try {
      URLBuilder(trimmed)
    } catch (_: URLParserException) {
      // Do not chain URLParserException because its message includes the full raw URL.
      throw IllegalArgumentException("Invalid baseUrl '$redactedUrl'.")
    }
  // Check before build() because URLBuilder.build() falls back to "localhost" when host is empty.
  require(builder.host.isNotEmpty()) { "Invalid baseUrl '$redactedUrl': host must not be empty." }
  return try {
    builder.build()
  } catch (_: URLDecodeException) {
    // Do not chain URLDecodeException because its message includes the raw undecoded value.
    throw IllegalArgumentException("Invalid baseUrl '$redactedUrl': invalid percent-encoding.")
  }
}

private fun findValidSchemeEnd(url: String): Int {
  val firstDelimiter =
    url.indexOfAny(charArrayOf('/', '\\', '?', '#')).let { if (it == -1) url.length else it }
  val schemeEnd = url.indexOf("://").takeIf { it in 1 until firstDelimiter } ?: return -1
  val scheme = url.substring(0, schemeEnd)
  return if (scheme.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }) {
    schemeEnd
  } else {
    -1
  }
}

private fun redactBaseUrlForError(trimmedUrl: String): String {
  val withoutQueryOrFragment = trimmedUrl.substringBefore('#').substringBefore('?')
  val schemeEnd = findValidSchemeEnd(withoutQueryOrFragment)
  val authorityStart = if (schemeEnd > 0) schemeEnd + 3 else 0
  val authorityEnd =
    withoutQueryOrFragment.indexOfAny(charArrayOf('/', '\\'), authorityStart).let {
      if (it == -1) withoutQueryOrFragment.length else it
    }
  val authority = withoutQueryOrFragment.substring(authorityStart, authorityEnd)
  val atIndex = authority.lastIndexOf('@')
  if (atIndex == -1) {
    return withoutQueryOrFragment
  }
  return withoutQueryOrFragment.substring(0, authorityStart) +
    authority.substring(atIndex + 1) +
    withoutQueryOrFragment.substring(authorityEnd)
}

private fun normalizeWebSocketBaseUrl(url: String, scheme: String): String {
  // RFC 6455 section 3 forbids fragments in WebSocket URIs.
  val withoutFragment = url.substringBefore('#')
  val schemeEnd = withoutFragment.indexOf("://")
  val wsScheme =
    when (scheme) {
      "http" -> "ws"
      "https" -> "wss"
      else -> scheme
    }
  return wsScheme + withoutFragment.substring(schemeEnd)
}

private fun appendWebSocketPath(baseUrl: String, wsPath: String): String {
  val queryIndex = baseUrl.indexOf('?')
  val pathPart = (if (queryIndex == -1) baseUrl else baseUrl.substring(0, queryIndex)).trimEnd('/')
  val query = if (queryIndex == -1) "" else baseUrl.substring(queryIndex)
  return "$pathPart/$wsPath$query"
}

// Default HTTP retry configuration. Keep aligned with _api_client.py in the Python SDK.
private const val DEFAULT_RETRY_ATTEMPTS = 5 // Including the initial call.
private const val DEFAULT_RETRY_INITIAL_DELAY = 1.0 // Seconds.
private const val DEFAULT_RETRY_MAX_DELAY = 60.0 // Seconds.
private const val DEFAULT_RETRY_EXP_BASE = 2.0
private const val DEFAULT_RETRY_JITTER = 1.0

private val DEFAULT_RETRY_HTTP_STATUS_CODES = listOf(408, 429, 500, 502, 503, 504, 529)

/**
 * Sends a request via [send], retrying according to [retryOptions]. A null [retryOptions] means a
 * single attempt. A retryable status is retried, as is an [IOException], since this client does not
 * set Ktor's `expectSuccess`.
 *
 * Only [IOException] is retried, matching the Java SDK. A malformed header or URL surfaces from
 * [send] as a different type and cannot succeed on a second attempt, so it is not retried.
 */
private suspend fun sendWithRetry(
  retryOptions: HttpRetryOptions?,
  send: suspend () -> HttpResponse,
): HttpResponse {
  val attempts = resolveRetryAttempts(retryOptions)
  val retryableCodes = resolveRetryableCodes(retryOptions)

  var attempt = 1
  while (true) {
    val response =
      try {
        send()
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        if (attempt >= attempts) {
          throw e
        }
        delay(retryBackoffMillis(attempt, retryOptions!!))
        attempt++
        continue
      }
    if (attempt >= attempts || response.status.value !in retryableCodes) {
      return response
    }
    delay(retryBackoffMillis(attempt, retryOptions!!))
    attempt++
  }
}

/** The total number of attempts to make, including the initial one. */
private fun resolveRetryAttempts(retryOptions: HttpRetryOptions?): Int =
  if (retryOptions == null) {
    1
  } else {
    maxOf(1, retryOptions.attempts ?: DEFAULT_RETRY_ATTEMPTS)
  }

/** The status codes worth retrying. An explicit list replaces the default set. */
private fun resolveRetryableCodes(retryOptions: HttpRetryOptions?): List<Int> =
  retryOptions?.httpStatusCodes?.takeIf { it.isNotEmpty() } ?: DEFAULT_RETRY_HTTP_STATUS_CODES

/**
 * Returns how long to wait, in milliseconds, before the attempt following [attempt], using
 * `min(initialDelay * expBase^(attempt-1) + U(0, jitter), maxDelay)`.
 */
internal fun retryBackoffMillis(attempt: Int, retryOptions: HttpRetryOptions): Long {
  val initialDelay = retryOptions.initialDelay ?: DEFAULT_RETRY_INITIAL_DELAY
  val maxDelay = retryOptions.maxDelay ?: DEFAULT_RETRY_MAX_DELAY
  val expBase = retryOptions.expBase ?: DEFAULT_RETRY_EXP_BASE
  val jitter = retryOptions.jitter ?: DEFAULT_RETRY_JITTER

  val seconds = (initialDelay * expBase.pow(attempt - 1)) + (Random.nextDouble() * jitter)
  return (minOf(seconds, maxDelay).coerceAtLeast(0.0) * 1000.0).toLong()
}

/** Merges two [HttpOptions] instances, with [other] overriding [this]. */
private fun HttpOptions.merge(other: HttpOptions?): HttpOptions {
  if (other == null) return this
  return this.copy(
    baseUrl = other.baseUrl ?: this.baseUrl,
    apiVersion = other.apiVersion ?: this.apiVersion,
    headers = mergeHeaders(this.headers, other.headers),
    timeout = other.timeout ?: this.timeout,
    retryOptions = other.retryOptions ?: this.retryOptions,
  )
}

/** Merges two [Map<String, String>] instances, with [override] overriding [base]. */
private fun mergeHeaders(
  base: Map<String, String>?,
  override: Map<String, String>?,
): Map<String, String>? {
  if (base == null) return override
  if (override == null) return base

  val result = base.toMutableMap()
  override.forEach { (key, value) ->
    if (key == "user-agent" || key == "x-goog-api-client") {
      val existing = result[key]
      if (existing != null) {
        result[key] = "$existing $value"
      } else {
        result[key] = value
      }
    } else {
      result[key] = value
    }
  }
  return result
}
