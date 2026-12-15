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

// Auto-generated code. Do not edit.

package com.google.genai.kotlin.types

import kotlinx.serialization.Serializable

/** Response message for PredictionService.GenerateContent. */
@Serializable
data class GenerateContentResponse(

  /** Used to retain the full HTTP response. */
  val sdkHttpResponse: HttpResponse? = null,

  /** Response variations returned by the model. */
  val candidates: List<Candidate>? = null,

  /**
   * Output only. Timestamp when the request is made to the server. This field is not supported in
   * Gemini API.
   */
  @Serializable(with = InstantSerializer::class) val createTime: Instant? = null,

  /** Output only. The model version used to generate the response. */
  val modelVersion: String? = null,

  /**
   * Output only. Content filter results for a prompt sent in the request. Note: Sent only in the
   * first stream chunk. Only happens when no candidates were generated due to content violations.
   */
  val promptFeedback: GenerateContentResponsePromptFeedback? = null,

  /**
   * Output only. response_id is used to identify each response. It is the encoding of the event_id.
   */
  val responseId: String? = null,

  /** Usage metadata about the response(s). */
  val usageMetadata: GenerateContentResponseUsageMetadata? = null,

  /**
   * Output only. The current model status of this model. This field is not supported in Gemini
   * platform.
   */
  val modelStatus: ModelStatus? = null,
) {

  /**
   * Returns the concatenation of all text parts in the response.
   *
   * If there are multiple candidates, returns the text from only the first one. If there are
   * non-text parts in the response, this returns only the text parts. Parts where [Part.thought] is
   * true are skipped.
   */
  val text: String?
    get() {
      val parts = parts ?: return null

      var concatenatedText = ""
      var anyTextPart = false

      for (part in parts) {
        if (part.thought == true) {
          continue
        }
        part.text?.let {
          anyTextPart = true
          concatenatedText += it
        }
      }

      return if (anyTextPart) concatenatedText else null
    }

  /**
   * Returns all the parts in the response.
   *
   * If there are multiple candidates, this returns the parts from only the first one.
   */
  val parts: List<Part>?
    get() = candidates?.firstOrNull()?.content?.parts

  /**
   * Returns the list of function calls in the response.
   *
   * If there are multiple candidates, this returns the function calls from only the first one.
   */
  val functionCalls: List<FunctionCall>?
    get() {
      val calls = parts?.mapNotNull { it.functionCall } ?: return null
      return if (calls.isEmpty()) null else calls
    }

  /**
   * Returns why the model stopped generating.
   *
   * If there are multiple candidates, this returns the reason from only the first one. It is null
   * while a streamed response is still in progress, and set on the chunk that ends it.
   */
  val finishReason: FinishReason?
    get() = candidates?.firstOrNull()?.finishReason

  /**
   * Returns the grounding metadata of the response, set when a grounding tool such as Google Search
   * was used, and null otherwise.
   *
   * If there are multiple candidates, this returns the metadata from only the first one.
   */
  val groundingMetadata: GroundingMetadata?
    get() = candidates?.firstOrNull()?.groundingMetadata

  /**
   * Returns the code the model asked to have run, when the code execution tool is enabled.
   *
   * If there are multiple candidates, this returns the code from only the first one, and if that
   * candidate holds several executable code parts, only the first of those.
   */
  val executableCode: String?
    get() = parts?.firstNotNullOfOrNull { it.executableCode }?.code

  /**
   * Returns the output of running the code the model asked to have run.
   *
   * If there are multiple candidates, this returns the output from only the first one, and if that
   * candidate holds several results, only the first of those.
   */
  val codeExecutionResult: String?
    get() = parts?.firstNotNullOfOrNull { it.codeExecutionResult }?.output

  /** Returns the prompt token count from the initial request prior to any continuation hops. */
  val initialPromptTokenCount: Int?
    get() = usageMetadata?.initialPromptTokenCount
}
