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

/** The type of tool that was called. */
@Serializable
@JvmInline
value class ToolType(val value: String) {
  override fun toString(): String = value

  companion object {

    /** Unspecified tool type. */
    val TOOL_TYPE_UNSPECIFIED = ToolType("TOOL_TYPE_UNSPECIFIED")

    /** Google search tool, maps to Tool.google_search.search_types.web_search. */
    val GOOGLE_SEARCH_WEB = ToolType("GOOGLE_SEARCH_WEB")

    /** Image search tool, maps to Tool.google_search.search_types.image_search. */
    val GOOGLE_SEARCH_IMAGE = ToolType("GOOGLE_SEARCH_IMAGE")

    /** URL context tool, maps to Tool.url_context. */
    val URL_CONTEXT = ToolType("URL_CONTEXT")

    /** Google maps tool, maps to Tool.google_maps. */
    val GOOGLE_MAPS = ToolType("GOOGLE_MAPS")

    /**
     * File search tool, maps to Tool.file_search. This enum value is not supported in Gemini
     * platform.
     */
    val FILE_SEARCH = ToolType("FILE_SEARCH")

    /** Media Processing tool types (e.g. video, audio, etc.). */
    val MEDIA_PROCESSING = ToolType("MEDIA_PROCESSING")
  }
}
