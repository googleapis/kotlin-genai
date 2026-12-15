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

/** Config for stream translation. */
@Serializable
data class TranslationConfig(

  /**
   * Optional. If `true`, the model will generate audio when the target language is spoken,
   * essentially it will parrot the input. If `false`, we will not produce audio for the target
   * language.
   */
  val echoTargetLanguage: Boolean? = null,

  /**
   * Required. The target language for translation. Supported values are BCP-47 language codes (e.g.
   * "en", "es", "fr").
   */
  val targetLanguageCode: String? = null,
)
