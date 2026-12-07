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
 * Optional image task.
 *
 * If not set, the model decides what to do from the prompt and input images.
 */
@Serializable
@JvmInline
value class ImageTask(val value: String) {
  override fun toString(): String = value

  companion object {

    /** The model decides what to do from the prompt and input images. */
    val TASK_UNSPECIFIED = ImageTask("TASK_UNSPECIFIED")

    /**
     * Upscales the input images to `image_size` without changing their content. Returns one image
     * per input image, in input order.
     */
    val UPSCALE = ImageTask("UPSCALE")

    /** Generates an image as separate SVG layers. */
    val SVG_LAYERING = ImageTask("SVG_LAYERING")
  }
}
