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

/**
 * A datatype containing media that is part of a `FunctionResponse` message.
 *
 * A `FunctionResponsePart` consists of data which has an associated datatype. A
 * `FunctionResponsePart` can only contain one of the accepted types in `FunctionResponsePart.data`.
 * A `FunctionResponsePart` must have a fixed IANA MIME type identifying the type and subtype of the
 * media if the `inline_data` field is filled with raw bytes.
 */
@Serializable
data class FunctionResponsePart(

  /** Inline media bytes. */
  val inlineData: FunctionResponseBlob? = null,

  /** URI based data. */
  val fileData: FunctionResponseFileData? = null,

  /**
   * Optional. The strategy used by the model to process this part's media. This field is only
   * meaningful for video parts (`inline_data` or `file_data` with a video MIME type). Non-video
   * parts ignore this field.
   */
  val mediaProcessing: MediaProcessing? = null,

  /** Media resolution for the input media. */
  val mediaResolution: PartMediaResolution? = null,

  /**
   * Optional. Video metadata. The metadata should only be specified while the video data is
   * presented in inline_data or file_data.
   */
  val videoMetadata: VideoMetadata? = null,

  /**
   * Optional. Document metadata. The metadata should only be specified while the document data is
   * presented in inline_data or file_data.
   */
  val documentMetadata: DocumentMetadata? = null,

  /**
   * Optional. Spreadsheet metadata. The metadata should only be specified while the spreadsheet
   * data is presented in inline_data or file_data.
   */
  val spreadsheetMetadata: SpreadsheetMetadata? = null,

  /**
   * Optional. Audio metadata. The metadata should only be specified while the audio data is
   * presented in inline_data or file_data.
   */
  val audioMetadata: AudioMetadata? = null,
)
