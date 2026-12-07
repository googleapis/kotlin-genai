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

/** How the model uses this image. */
@Serializable
@JvmInline
value class ImageReferenceType(val value: String) {
  override fun toString(): String = value

  companion object {

    /** Default value. No masked-editing role is assigned to the image. */
    val REFERENCE_TYPE_UNSPECIFIED = ImageReferenceType("REFERENCE_TYPE_UNSPECIFIED")

    /**
     * The image to edit; the mask is applied to it. At most one per turn. If no image is marked,
     * the model selects the image to edit.
     */
    val BASE_IMAGE = ImageReferenceType("BASE_IMAGE")

    /**
     * A mask over the base image. White pixels mark the area to edit. Exactly one per masked edit;
     * must match the base image's size.
     */
    val MASK = ImageReferenceType("MASK")
  }
}
