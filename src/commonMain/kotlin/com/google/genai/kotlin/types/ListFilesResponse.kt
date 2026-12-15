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

/** Response for the list files method. */
@Serializable
data class ListFilesResponse(

  /** Used to retain the full HTTP response. */
  val sdkHttpResponse: HttpResponse? = null,

  /**
   * A token that can be sent as a `page_token` into a subsequent `ListFiles` call. This field is
   * not supported in Gemini platform.
   */
  val nextPageToken: String? = null,

  /** The list of `File`s. This field is not supported in Gemini platform. */
  val files: List<File>? = null,

  /** The files. This field is not supported in Gemini API. */
  val data: List<ClaudeFile>? = null,

  /**
   * Opaque cursor for the next page. Unset on the last page, and always unset when `ids` was
   * supplied, since batch fetch is single-page. This field is not supported in Gemini API.
   */
  val nextPage: String? = null,
)
