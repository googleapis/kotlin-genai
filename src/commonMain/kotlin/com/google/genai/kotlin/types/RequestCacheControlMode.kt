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
 * Request-level prefix caching mode.
 *
 * Omitting `cache_control` applies the project or platform default. This enum is not supported in
 * Gemini platform.
 */
@Serializable
@JvmInline
value class RequestCacheControlMode(val value: String) {
  override fun toString(): String = value

  companion object {

    /**
     * Unspecified caching mode. Set `mode` explicitly when `cache_control` is provided on the
     * request.
     */
    val MODE_UNSPECIFIED = RequestCacheControlMode("MODE_UNSPECIFIED")

    /** Disables all cache writes for this request while still allowing cached-read lookups. */
    val OFF = RequestCacheControlMode("OFF")
  }
}
