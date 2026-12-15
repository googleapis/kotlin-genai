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

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

/**
 * The strategy used by the model to process this part's media. This field is only meaningful for
 * video parts (`inline_data` or `file_data` with a video MIME type). Non-video parts ignore this
 * field.
 */
@Serializable
@JvmInline
value class MediaProcessing(val value: String) {
  override fun toString(): String = value

  companion object {

    /** Default value. The model uses its specific default processing strategy. */
    val MEDIA_PROCESSING_UNSPECIFIED = MediaProcessing("MEDIA_PROCESSING_UNSPECIFIED")

    /**
     * Fixed-rate frame extraction. The model extracts frames at a fixed rate and places all of them
     * into the context.
     */
    val STATIC = MediaProcessing("STATIC")

    /**
     * Model-driven dynamic navigation. The model dynamically navigates the media. This is
     * recommended for most use cases.
     */
    val AGENTIC = MediaProcessing("AGENTIC")

    /**
     * The server picks STATIC or AGENTIC for each video based on its duration. Short videos are
     * processed statically and long videos agentically.
     */
    val AUTO = MediaProcessing("AUTO")
  }
}
