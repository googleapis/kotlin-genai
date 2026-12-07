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

/** Background transparency mode for generated images. */
@Serializable
@JvmInline
value class Background(val value: String) {
  override fun toString(): String = value

  companion object {

    /** Default value. Treated as `AUTO`. */
    val BACKGROUND_UNSPECIFIED = Background("BACKGROUND_UNSPECIFIED")

    /**
     * The model automatically decides whether the background is transparent or opaque based on the
     * prompt. Supported when the output MIME type is `image/png`, `image/jpeg`, or unset (when
     * unset, transparent images are returned as `image/png` and opaque images as `image/jpeg`).
     */
    val AUTO = Background("AUTO")

    /**
     * Generates an image with a transparent background. Supported when the output MIME type is
     * `image/png` or unset (unset returns `image/png`); fails with `INVALID_ARGUMENT` when the
     * output MIME type is `image/jpeg`.
     */
    val TRANSPARENT = Background("TRANSPARENT")

    /** Generates an image with an opaque background. */
    val OPAQUE = Background("OPAQUE")
  }
}
