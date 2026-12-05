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
import com.google.genai.kotlin.types.HttpRetryOptions
import com.google.testserver.TestServer
import com.google.testserver.TestServerOptions
import io.mockk.every
import io.mockk.mockkStatic
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * Base class for tests that utilize the `test-server` to mock Gemini API responses.
 *
 * Concrete test classes should extend this class to automatically benefit from the test server
 * setup.
 */
open class BaseTestServer {

  protected lateinit var testServer: TestServer
  protected lateinit var testMode: String
  protected lateinit var project: String
  protected lateinit var location: String
  protected lateinit var apiKey: String

  @BeforeTest
  fun setUp() {
    try {
      mockkStatic("com.google.genai.kotlin.SecurityContextKt")
      every { validateSecurityContext(any(), any(), any()) } returns Unit
    } catch (_: Throwable) {
      // Ignore if static mocking is unsupported on current platform/runtime
    }
    testMode = System.getenv("TEST_MODE")?.takeIf { it.isNotEmpty() } ?: "replay"
    project = System.getenv("GOOGLE_CLOUD_PROJECT")?.takeIf { it.isNotEmpty() } ?: "test-project"
    location =
      if (testMode == "replay") {
        "global"
      } else {
        System.getenv("GOOGLE_CLOUD_LOCATION")?.takeIf { it.isNotEmpty() } ?: "global"
      }
    apiKey = System.getenv("GOOGLE_API_KEY")?.takeIf { it.isNotEmpty() } ?: "test-api-key"

    val options =
      TestServerOptions(
        configPath = "src/commonTest/resources/test-server.yml",
        // GOOGLE_GENAI_RECORDING_DIR lets a record-mode run write elsewhere, so it does not
        // regenerate the checked-in recordings.
        recordingDir =
          System.getenv("GOOGLE_GENAI_RECORDING_DIR")?.takeIf { it.isNotEmpty() }
            ?: "src/commonTest/resources/recordings",
        mode = testMode,
        testServerSecrets =
          redactionSecrets(project, apiKey, System.getenv("GOOGLE_GENAI_TEST_SECRETS")),
        outDir = File(System.getProperty("java.io.tmpdir"), "google_genai_test_server"),
      )
    testServer = TestServer(options)
    testServer.start()
  }

  @AfterTest
  fun tearDown() {
    testServer.stop()
  }

  /**
   * Retry options for this test's client. Null means a single attempt; only the shared integration
   * suite opts in, so no other test's behaviour changes.
   */
  protected open val testRetryOptions: HttpRetryOptions? = null

  /** Creates a [Client] configured to use the test server. */
  fun createClient(
    enterprise: Boolean,
    testName: String,
    locationOverride: String? = null,
    apiVersionOverride: String? = null,
  ): Client {
    val effectiveLocation = locationOverride ?: location
    val port =
      if (enterprise) {
        when (effectiveLocation) {
          "global" -> 1455
          "us" -> 1456
          "us-central1" -> 1454
          else ->
            throw IllegalArgumentException("Unsupported location for tests: $effectiveLocation")
        }
      } else {
        1453
      }
    val httpOptions =
      HttpOptions(
        baseUrl = "http://127.0.0.1:$port",
        // Checked-in Gemini API recordings were recorded against v1beta.
        apiVersion =
          apiVersionOverride ?: if (!enterprise && testMode == "replay") "v1beta" else null,
        headers = mapOf("Test-Name" to testName),
        // Replay never returns a retryable status, so only pay for this on live runs.
        retryOptions = if (testMode == "replay") null else testRetryOptions,
      )
    if (enterprise) {
      val creds =
        if (testMode == "replay") {
          GoogleCredentials.create(AccessToken("test-token", null))
        } else {
          null
        }
      return Client(
        project = project,
        location = effectiveLocation,
        credentials = creds,
        enterprise = enterprise,
        httpOptions = httpOptions,
      )
    } else {
      return Client(apiKey = apiKey, enterprise = enterprise, httpOptions = httpOptions)
    }
  }
}

/**
 * Builds the comma-separated literals the `test-server` rewrites to `REDACTED` as it records.
 *
 * The redactor only matches literals it was handed, and the Gemini Enterprise Agent Platform API
 * normalises resource names to the project *number*. A session recording with the project *ID* in
 * `GOOGLE_CLOUD_PROJECT` therefore publishes the number in plain text, which is how a batch of
 * recordings once shipped with it. `GOOGLE_GENAI_TEST_SECRETS` carries the values the project
 * environment variable cannot: that project's other form, and any second project a test reaches.
 */
internal fun redactionSecrets(project: String, apiKey: String, extraSecrets: String?): String =
  (listOf(project, apiKey) + extraSecrets.orEmpty().split(','))
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinct()
    .joinToString(",")
