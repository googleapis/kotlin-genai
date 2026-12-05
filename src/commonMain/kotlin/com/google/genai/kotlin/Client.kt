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

import com.google.genai.kotlin.types.ClientOptions
import com.google.genai.kotlin.types.HttpOptions

/**
 * The main entry point for the Google Gen AI SDK.
 *
 * **Note on Mobile Security:** While this SDK supports Android targets via Kotlin Multiplatform, it
 * is intended for server-side use or secure backend environments. We strongly discourage embedding
 * API keys or Google Cloud IAM credentials (such as Service Account JSON keys or OAuth tokens)
 * directly into public mobile client applications without protection. For public mobile apps
 * connecting directly from client devices, please use
 * [Firebase AI Logic](https://firebase.google.com/docs/ai-logic) with Firebase App Check enabled.
 *
 * Usage:
 * ```
 * val client = Client(apiKey = "YOUR_API_KEY")
 * val response = client.models.generateContent("gemini-3.5-flash", "Hello, world!")
 * println(response.text)
 * ```
 */
class Client
internal constructor(
  apiKey: String? = null,
  project: String? = null,
  location: String? = null,
  credentials: GoogleCredentials? = null,
  enterprise: Boolean? = null,
  httpOptions: HttpOptions? = null,
  internal val clientOptions: ClientOptions? = null,
  private val environment: Environment = getDefaultEnvironment(),
  engine: io.ktor.client.engine.HttpClientEngine? = null,
) : AutoCloseable {

  /**
   * Constructs a Client instance for either the Gemini Developer API or the Gemini Enterprise API.
   *
   * @param apiKey The API key to use. For the Gemini Developer API or the Gemini Enterprise API.
   * @param project The Google Cloud project ID. For the Gemini Enterprise API only.
   * @param location The Google Cloud location. For the Gemini Enterprise API only.
   * @param credentials The Google credentials to use. For the Gemini Enterprise API only.
   * @param enterprise Explicitly set whether to use the Gemini Enterprise API. Defaults to false or
   *   from environment variable GOOGLE_GENAI_USE_ENTERPRISE.
   * @param httpOptions Custom HTTP options for the client.
   * @param clientOptions Options for configuring the client.
   */
  constructor(
    apiKey: String? = null,
    project: String? = null,
    location: String? = null,
    credentials: GoogleCredentials? = null,
    enterprise: Boolean? = null,
    httpOptions: HttpOptions? = null,
    clientOptions: ClientOptions? = null,
  ) : this(
    apiKey = apiKey,
    project = project,
    location = location,
    credentials = credentials,
    enterprise = enterprise,
    httpOptions = httpOptions,
    clientOptions = clientOptions,
    environment = getDefaultEnvironment(),
  )

  /**
   * The API key used for authentication with the Gemini Developer API or the Gemini Enterprise API.
   */
  val apiKey: String?

  /** The Google Cloud project ID used for the Gemini Enterprise API. */
  val project: String?

  /** The Google Cloud location used for the Gemini Enterprise API. */
  val location: String?

  /** Whether the client is configured to use the Gemini Enterprise API. */
  val enterprise: Boolean

  /**
   * Whether no API version was configured via [HttpOptions.apiVersion] or the
   * `GOOGLE_GENAI_API_VERSION` environment variable, so the client is using the SDK's default API
   * version for its backend.
   */
  val isDefaultApiVersion: Boolean

  internal val httpClient: ApiClient

  init {
    val envEnterprise = env("GOOGLE_GENAI_USE_ENTERPRISE")
    val useEnterprise = enterprise ?: envEnterprise?.equals("true", ignoreCase = true) ?: false

    val envApiVersion =
      when (val raw = env("GOOGLE_GENAI_API_VERSION")) {
        "beta" -> if (useEnterprise) "v1beta1" else "v1beta"
        else -> raw
      }
    val resolvedHttpOptions =
      if (httpOptions?.apiVersion == null && envApiVersion != null) {
        (httpOptions ?: HttpOptions()).copy(apiVersion = envApiVersion)
      } else {
        httpOptions
      }

    val envApiKey = env("GOOGLE_API_KEY") ?: env("GEMINI_API_KEY")
    val envProject = env("GOOGLE_CLOUD_PROJECT")
    val envLocation = env("GOOGLE_CLOUD_LOCATION")

    var resolvedApiKey: String? = apiKey ?: envApiKey
    var resolvedProject: String? = project ?: envProject
    var resolvedLocation: String? = location ?: envLocation

    val hasApiKey = apiKey != null
    val hasCredentials = credentials != null
    val hasProject = project != null
    val hasLocation = location != null

    val hasEnvApiKey = envApiKey != null
    val hasEnvProject = envProject != null
    val hasEnvLocation = envLocation != null

    if ((hasProject || hasLocation) && !useEnterprise) {
      throw IllegalArgumentException(
        "Project and location are not supported for the Gemini API backend."
      )
    }

    if (hasCredentials && hasApiKey) {
      throw IllegalArgumentException(
        "Credentials and API key are mutually exclusive in the client initializer. Please provide only one of them."
      )
    }

    if (hasCredentials && hasEnvApiKey) {
      resolvedApiKey = null
    }

    if (hasApiKey && !hasProject && !hasLocation && (hasEnvProject || hasEnvLocation)) {
      resolvedProject = null
      resolvedLocation = null
    } else if ((hasProject || hasLocation) && !hasApiKey && hasEnvApiKey) {
      resolvedApiKey = null
    } else if (
      !hasProject && !hasLocation && !hasApiKey && (hasEnvProject || hasEnvLocation) && hasEnvApiKey
    ) {
      if (useEnterprise) {
        resolvedApiKey = null
      } else {
        resolvedProject = null
        resolvedLocation = null
      }
    }

    val customBaseUrl = resolvedHttpOptions?.baseUrl?.takeIf { it.isNotBlank() }
    val isGatewayMode =
      useEnterprise &&
        customBaseUrl != null &&
        resolvedProject == null &&
        resolvedApiKey == null &&
        !hasCredentials &&
        !hasLocation &&
        !isGoogleApisHost(parseValidatedBaseUrl(customBaseUrl))
    if (isGatewayMode) {
      resolvedLocation = null
    }

    if (useEnterprise && resolvedLocation == null && !isGatewayMode) {
      resolvedLocation = "global"
    }

    if (!useEnterprise && resolvedApiKey == null) {
      throw IllegalArgumentException("For Gemini APIs, API key must be set.")
    }

    if (useEnterprise && resolvedProject == null && resolvedApiKey == null && !isGatewayMode) {
      throw IllegalArgumentException(
        "For Gemini Enterprise Agent Platform APIs, either project or API key must be set."
      )
    }

    val resolvedCredentials =
      if (!useEnterprise || resolvedProject == null || resolvedApiKey != null) {
        null
      } else {
        credentials ?: getDefaultCredentials()
      }

    // Left null when the caller supplied nothing, so ApiClient creates the engine and owns closing
    // it. An engine we were handed stays the caller's to close.
    val suppliedEngine = engine ?: clientOptions?.customHttpClient

    httpClient =
      ApiClient(
        apiKey = resolvedApiKey,
        project = resolvedProject,
        location = resolvedLocation,
        credentials = resolvedCredentials,
        enterprise = useEnterprise,
        httpOptions = resolvedHttpOptions,
        engine = suppliedEngine,
        proxyOptions = clientOptions?.proxyOptions,
        isGatewayMode = isGatewayMode,
      )

    this.apiKey = resolvedApiKey
    this.project = resolvedProject
    this.location = resolvedLocation
    this.enterprise = useEnterprise
    this.isDefaultApiVersion = httpOptions?.apiVersion == null && envApiVersion == null

    validateSecurityContext(resolvedApiKey != null, resolvedCredentials != null, isGatewayMode)
  }

  /** Service for interacting with Models API. */
  val models = Models(httpClient)

  /** Factory for multi-turn chat sessions. */
  val chats = Chats(models)

  /** Service for interacting with Caches API. */
  val caches = Caches(httpClient)

  /** Service for interacting with Tunings API. */
  val tunings = Tunings(httpClient)

  /** Service for interacting with Batches API. */
  val batches = Batches(httpClient)

  /** Service for interacting with Files API. */
  val files = Files(httpClient)

  /** Service for interacting with Live API. */
  val live = Live(httpClient)

  /** Service for interacting with Auth Tokens API. */
  @ExperimentalGenAiApi val authTokens = Tokens(httpClient)

  /** Closes the Client instance and its underlying HTTP client. */
  override fun close() {
    httpClient.close()
  }

  /** Reads [name] from the environment, treating an empty value as unset. */
  private fun env(name: String): String? = environment.get(name)?.takeIf { it.isNotEmpty() }
}
