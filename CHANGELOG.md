# Changelog

## [2.8.0](https://github.com/googleapis/kotlin-genai/compare/v2.7.0...v2.8.0) (2026-12-23)


### Features

* update discovery doc ([729996d](https://github.com/googleapis/kotlin-genai/commit/729996d6c5cfb29d5f25da322ffcb8ae8e93cdc4))


### Performance Improvements

* speed up parsing of float-heavy responses like embedContent ([3621ad1](https://github.com/googleapis/kotlin-genai/commit/3621ad1ad2a23932e8efd0eeead1a14463bbf60a))

## [2.7.0](https://github.com/googleapis/kotlin-genai/compare/v2.6.0...v2.7.0) (2026-12-16)


### Features

* add MediaProcessing.AUTO enum value for video processing ([49c0269](https://github.com/googleapis/kotlin-genai/commit/49c0269cc00b3b36bffaee26d257cfc9b5f7ea3a))


### Bug Fixes

* validate URL path parameters in template formatting, Files, and downloadMedia ([d449764](https://github.com/googleapis/kotlin-genai/commit/d4497647c91b60d14bf204e3feadc986c46d15b7))


### Documentation

* refresh discovery docstrings and Gemini platform support notes ([309aff1](https://github.com/googleapis/kotlin-genai/commit/309aff1a0fdefdc713cb255b3fccdfd210406cfb))
* update discovery doc ([6c24af1](https://github.com/googleapis/kotlin-genai/commit/6c24af1285c45eb89003f33316583492116e0201))

## [2.6.0](https://github.com/googleapis/kotlin-genai/compare/v2.5.0...v2.6.0) (2026-12-09)


### Features

* expose cache_control on GenerateContentConfig ([1d7d876](https://github.com/googleapis/kotlin-genai/commit/1d7d8762ac4b4736d86839118ce7e8f61b726f59))
* update discovery doc ([6cc1b34](https://github.com/googleapis/kotlin-genai/commit/6cc1b34f8a6c2c68dd4e505af1e0ccac00ad6c4c))


### Documentation

* update AutomaticActivityDetection.prefix_padding_ms docstring ([e42d6a3](https://github.com/googleapis/kotlin-genai/commit/e42d6a3e6be04b8eabd3620dfa774c27df462986))

## [2.5.0](https://github.com/googleapis/kotlin-genai/compare/v2.4.0...v2.5.0) (2026-12-07)


### Features

* Add `ImageConfig.background`, `ImageConfig.task` and `Part.image_metadata` ([48186d4](https://github.com/googleapis/kotlin-genai/commit/48186d4e20b4847734413afb4492c0e0eae59c0f))
* retry HTTP 529 by default; 529 is raised as a server error, and 429 is still retried (this feature will be ready after Jan 15 2027) ([6a2545f](https://github.com/googleapis/kotlin-genai/commit/6a2545f475b367b934ae91eef2012356f6ce719a))
* support custom API gateway base URLs for Gemini platform Live sessions ([e58dead](https://github.com/googleapis/kotlin-genai/commit/e58deadfc5e311ed3a3e3782d1a2f1aa4b541fff))


### Bug Fixes

* expose service_tier on GenerateContentResponseUsageMetadata ([c4d1f9b](https://github.com/googleapis/kotlin-genai/commit/c4d1f9be4062a9d022394b9d5ef26758ee389c5b))
* preserve Candidate.finishMessage in Gemini Developer API responses ([22da184](https://github.com/googleapis/kotlin-genai/commit/22da184b3ef12d898a26b3382c6ac9b6708590ef))
* send audioStreamEnd to the Gemini platform API in LiveSession.sendRealtimeInput ([0302eb7](https://github.com/googleapis/kotlin-genai/commit/0302eb7eeffe27cf132c5447aee2900f920b99db))

## [2.4.0](https://github.com/googleapis/kotlin-genai/compare/v2.3.0...v2.4.0) (2026-12-02)


### Features

* support batch inputs and usage metadata for Gemini embedding models on the Gemini platform ([a544aa4](https://github.com/googleapis/kotlin-genai/commit/a544aa4568b109901f75a7da196c76987ecd710c))
* support server-side tool invocations on the Gemini platform ([fc349c4](https://github.com/googleapis/kotlin-genai/commit/fc349c472bd58e18fb013b6e83d3dedf39ab01f5))


### Bug Fixes

* preserve query strings in Live API WebSocket base URLs ([3455871](https://github.com/googleapis/kotlin-genai/commit/34558711e5522317ff25f839a7c5c62d36e373b0))


### Documentation

* update the new brand name ([1277b25](https://github.com/googleapis/kotlin-genai/commit/1277b2519491c49525048fe4b16ddeba91c32aa6))

## [2.3.0](https://github.com/googleapis/kotlin-genai/compare/v2.2.0...v2.3.0) (2026-11-20)


### Bug Fixes

* Expose Client.isDefaultApiVersion to detect unconfigured API version ([62a1402](https://github.com/googleapis/kotlin-genai/commit/62a1402432478f83d0e0d56656eb21f9d6c37ec0))


### Documentation

* note that the Live API and caches are not available on v1 ([c84e343](https://github.com/googleapis/kotlin-genai/commit/c84e343f4267da9a0fedc9ee7b027d952decd7ff))

## [2.2.0](https://github.com/googleapis/kotlin-genai/compare/v2.1.0...v2.2.0) (2026-11-16)


### Features

* Add `XHIGH` and `xhigh` to `ThinkingLevel` across GenAI SDKs and CLI. ([5255c33](https://github.com/googleapis/kotlin-genai/commit/5255c33e014c335a0555b38c0435a6d490e33152))
* Add missing enum values to FinishReason and ReinforcementTuningThinkingLevel ([f7a1118](https://github.com/googleapis/kotlin-genai/commit/f7a11181277ae353dfee7a550cfb515e942c31b3))


### Documentation

* note that some models are not available on v1 ([c854ad1](https://github.com/googleapis/kotlin-genai/commit/c854ad1cad3eb5dba2a9ae9d823986f132e113d3))

## [2.1.0](https://github.com/googleapis/kotlin-genai/compare/v2.0.0...v2.1.0) (2026-11-09)


### Features

* Add `proactive_video` to `ProactivityConfig` for the Live API. ([078f1f6](https://github.com/googleapis/kotlin-genai/commit/078f1f6a3599a91551479a060e1310d9095e4ead))
* add usage_metadata (including traffic_type) and truncated to EmbedContentResponse for Gemini Enterprise API ([e172e25](https://github.com/googleapis/kotlin-genai/commit/e172e2546a4d4cfe7d83e71044498040e77695cf))


### Documentation

* update documentation links from ai.google.dev to aistudio.google.com. ([c1d2493](https://github.com/googleapis/kotlin-genai/commit/c1d2493c403c5403365ea9ccaad715a4388d8e14))

## [2.0.0](https://github.com/googleapis/kotlin-genai/compare/v1.8.0...v2.0.0) (2026-11-06)


### ⚠ BREAKING CHANGES

* **Default Gemini Developer API version is now `v1` (was `v1beta`)** ([50d3969](https://github.com/googleapis/kotlin-genai/commit/50d3969c74781334e78418697879c6bc3e7065b4))
  * Clients targeting the **Gemini Developer API** now default to API version `v1` instead of `v1beta`.
  * **No effect on Gemini Enterprise (Vertex AI) defaults:** Clients with `enterprise = true` are **unaffected** by this default change and continue to default to `v1beta1`.
  * **Some models are not available on `v1`, notably:** the `gemini-flash-latest`, `gemini-flash-lite-latest` and `gemini-pro-latest` aliases, and some `-preview` models. They exist only on `v1beta`. To keep using them, use a specific stable model version, or switch back to `v1beta` as shown below.
  * **The Live API and context caching (`caches`) are not available on `v1`.** The Gemini Developer API serves them only on `v1beta`. To keep using them, switch back to `v1beta` as shown below.
  * **How to configure or restore the previous default via environment variable:** Set `GOOGLE_GENAI_API_VERSION` (works for both Gemini Developer API and Enterprise / Vertex AI clients when no version is set in code):
    ```bash
    # Restores the beta default ('v1beta' on Gemini Developer API, 'v1beta1' on Enterprise / Vertex AI)
    export GOOGLE_GENAI_API_VERSION=beta

    # Or set an explicit API version string on either platform (e.g. 'v1', 'v1beta', 'v1beta1')
    export GOOGLE_GENAI_API_VERSION=v1beta
    ```
  * **How to set the API version in code:** Pass `HttpOptions` when constructing `Client` (takes precedence over `GOOGLE_GENAI_API_VERSION`):
    ```kotlin
    import com.google.genai.kotlin.Client
    import com.google.genai.kotlin.types.HttpOptions

    val client = Client(
        httpOptions = HttpOptions(apiVersion = "v1beta")
    )
    ```

### Features

* Add `source_text` to `AudioTranscriptionConfig` and `SmartTranscriptionMode`. ([79ab317](https://github.com/googleapis/kotlin-genai/commit/79ab31759d31f9bd6899eefe6bfff1bda1d73f5c))
* Add MALFORMED_RESPONSE to FinishReason ([e7e35bd](https://github.com/googleapis/kotlin-genai/commit/e7e35bd4b18b00a196d388009bd4089174747ef3)), refs [#2937](https://github.com/googleapis/kotlin-genai/issues/2937)
* default Gemini API version to v1 instead of v1beta across SDKs ([50d3969](https://github.com/googleapis/kotlin-genai/commit/50d3969c74781334e78418697879c6bc3e7065b4))
* support GOOGLE_GENAI_API_VERSION environment variable across SDKs ([50d3969](https://github.com/googleapis/kotlin-genai/commit/50d3969c74781334e78418697879c6bc3e7065b4))
* update discovery doc ([94b93c5](https://github.com/googleapis/kotlin-genai/commit/94b93c54b9644575c57cbf3f922f39b6a1928b54))


### Bug Fixes

* respect configured and default API version for Gemini API file uploads across SDKs ([914c382](https://github.com/googleapis/kotlin-genai/commit/914c382bf6b457f180c96dd895cbe018809aca76))
* route the eu location to the multi-regional endpoint of Gemini Enterprise API ([88010ea](https://github.com/googleapis/kotlin-genai/commit/88010ea906177070d5be2f9bfe3e9d5bf883d26b)), refs [#213](https://github.com/googleapis/kotlin-genai/issues/213)


### Miscellaneous Chores

* set version to 2.0.0 ([bd83d2e](https://github.com/googleapis/kotlin-genai/commit/bd83d2e53dcca5b76cbe34a3c2bdd64e41c782a9))

## [1.8.0](https://github.com/googleapis/kotlin-genai/compare/v1.7.0...v1.8.0) (2026-10-28)


### Features

* support video understanding in Gemini Developer API ([b6b7868](https://github.com/googleapis/kotlin-genai/commit/b6b7868a0858bc6c769e33bb2216edc41b25fa18))

## [1.7.0](https://github.com/googleapis/kotlin-genai/compare/v1.6.0...v1.7.0) (2026-10-22)


### Features

* Add `store` to `GenerateContentConfig` (Gemini Developer API only) and `labels` to `LiveConnectConfig`. ([e347d28](https://github.com/googleapis/kotlin-genai/commit/e347d2873d46e2024da0cbbf5e1015bae9526745))
* Add generation_output_config to GenerateContentConfig ([39eb8ca](https://github.com/googleapis/kotlin-genai/commit/39eb8ca53c5846852a9d19752f66cbd7255ed201))
* Add Live API in-session context updates (`send_context_update`) and types across GenAI SDKs. ([5cd0f26](https://github.com/googleapis/kotlin-genai/commit/5cd0f2648702e8b9a3799b18764541467df162e3))
* update discovery doc ([a05404a](https://github.com/googleapis/kotlin-genai/commit/a05404ad741dbc1d35b2079517ba89facd9a9626))


### Bug Fixes

* clear continuation state and preserve prompt feedback when continuation hop returns no candidates ([5df07f9](https://github.com/googleapis/kotlin-genai/commit/5df07f9460b59cf1f33d9e24e501f1107a91a52f))
* fix the grounding metadata merging for automatic continuation in generate content and generate content stream ([ce48483](https://github.com/googleapis/kotlin-genai/commit/ce48483c6c81957f0d745ce74fd6aa026f71d6fb))
* **genai:** raise mid-stream SSE errors and dropped connections consistently across SDKs; add continuation conformance tests ([6b028d7](https://github.com/googleapis/kotlin-genai/commit/6b028d73cd514afe95c7214c6a7d06e737f253ca))
* make continuation streams retry dropped hops, stop on prompt_feedback, and keep real errors in generate_content ([82553e1](https://github.com/googleapis/kotlin-genai/commit/82553e1b2f130bb62509fc2bc12276dfe80e6596))

## [1.6.0](https://github.com/googleapis/kotlin-genai/compare/v1.5.0...v1.6.0) (2026-10-11)


### Features

* accumulate streaming continuation usage metadata and expose initialPromptTokenCount ([3dd8774](https://github.com/googleapis/kotlin-genai/commit/3dd877450a8acde2fed043f694cbd1020e4f0649))
* add automatic continuation to chat sessions ([1fcb193](https://github.com/googleapis/kotlin-genai/commit/1fcb193418ecd1164161803415e3d54b07ed28e9))
* add automatic continuation to generateContent ([002b843](https://github.com/googleapis/kotlin-genai/commit/002b843f1eba8baf20ccc32b59fe6df7eb711866))
* Add startOffset/endOffset to Transcription and interimTranscriptTimestampEnabled to RealtimeInputConfig ([2ef1ae1](https://github.com/googleapis/kotlin-genai/commit/2ef1ae106ef6b2896a4802a10554fcb4a4d59869))
* upgrade Ktor to 3.0.3 and kotlinx-coroutines to 1.9.0 ([8da25c1](https://github.com/googleapis/kotlin-genai/commit/8da25c12a0850e6b1905f86d397d94f74425ed34))


### Bug Fixes

* clear intermediate CONTINUATION finishReason in streaming continuation ([d3f4ba7](https://github.com/googleapis/kotlin-genai/commit/d3f4ba721a1a415c67f38f842d3f15a3621810f6))
* resume streaming generation from the latest checkpoint continuation token on mid-stream errors or cutoffs ([9d23d4d](https://github.com/googleapis/kotlin-genai/commit/9d23d4d81af9a08994715c3b8fd6b5cd8222324c))

## [1.5.0](https://github.com/googleapis/kotlin-genai/compare/v1.4.0...v1.5.0) (2026-10-07)


### Features

* update discovery doc ([a304d6a](https://github.com/googleapis/kotlin-genai/commit/a304d6ae0ad484f3f9488de94dd7bc1354e2ed31))


### Bug Fixes

* cancel the upload channel when files.upload fails in Enterprise mode ([4b91b0d](https://github.com/googleapis/kotlin-genai/commit/4b91b0d0d5ff25e9950267081c9837662d81541d))
* do not treat a custom host merely ending in googleapis.com as a Google host ([5e86bf3](https://github.com/googleapis/kotlin-genai/commit/5e86bf3d467c1e571cb1bde5f99762b2fbf83b46))
* handle non-object JSON error responses in GenAiApiException.throwFromResponse ([ba654f1](https://github.com/googleapis/kotlin-genai/commit/ba654f1c9d41326ac62d050ab667db9d0920736c))
* replace caller-supplied auth headers instead of appending duplicate values ([ed6afd1](https://github.com/googleapis/kotlin-genai/commit/ed6afd1f0341a76c733e362b26b688f49b44dd54))


### Documentation

* update generated SDK docstring examples to use gemini-flash-latest ([a196765](https://github.com/googleapis/kotlin-genai/commit/a1967650f894ced69de13690fba976e6f93d2d99))

## [1.4.0](https://github.com/googleapis/kotlin-genai/compare/v1.3.0...v1.4.0) (2026-10-01)


### Features

* support continuation_token in GenerateContent ([ae4f0b3](https://github.com/googleapis/kotlin-genai/commit/ae4f0b3d9b037f445420b45f6adf4307bdf9317e))


### Bug Fixes

* send X-Server-Timeout when a request timeout is set ([26c0eb3](https://github.com/googleapis/kotlin-genai/commit/26c0eb3e6464064af84ec1af3d3afddaa5775673))

## [1.3.0](https://github.com/googleapis/kotlin-genai/compare/v1.2.0...v1.3.0) (2026-09-29)


### Features

* add gcs_metrics_uri for exporting tuning job metrics. ([d44fee9](https://github.com/googleapis/kotlin-genai/commit/d44fee90628b6ad56ef14892df6cf0c914263a0e))
* include labels for LiveClientSetup ([787c913](https://github.com/googleapis/kotlin-genai/commit/787c913fd8f03975ebd5869f4f0f0df872f4b7e3))


### Bug Fixes

* close the Live WebSocket session when connection setup fails ([2202af3](https://github.com/googleapis/kotlin-genai/commit/2202af329e0205d3ec801589f8e9f575def2d2ea))

## [1.2.0](https://github.com/googleapis/kotlin-genai/compare/v1.1.0...v1.2.0) (2026-09-22)


### Features

* expose SpeechMetadata, VoiceConfig.voice, and SpeechAnnotation in public GenAI SDKs ([7825166](https://github.com/googleapis/kotlin-genai/commit/782516663a2f2f90c6be3036aefc44d24cfbaebc))
* support labels for Gemini API GenerateContent ([037ebe4](https://github.com/googleapis/kotlin-genai/commit/037ebe4c7de151ba59b341a052e76302922c2a0c))
* update discovery doc ([6e96f1c](https://github.com/googleapis/kotlin-genai/commit/6e96f1c1b053e6168d73c227a69947ed38ceb132))


### Bug Fixes

* close the HTTP engine on Client.close() so the JVM can exit promptly ([b7867e2](https://github.com/googleapis/kotlin-genai/commit/b7867e2f2d0899034dc396f17b20753a9ccb24c8))
* do not treat a collector's exception as a Live connection failure ([d104b8a](https://github.com/googleapis/kotlin-genai/commit/d104b8a31daead39072287c1a65b03cc0c719dd0))
* give enum classes a toString() that returns the value ([effb6ca](https://github.com/googleapis/kotlin-genai/commit/effb6ca63281c57735ae84a19b0ffc11b94d8ea1))
* surface an error delivered inside a streaming response ([43ba9db](https://github.com/googleapis/kotlin-genai/commit/43ba9db183af8ab3f178e584e0e1bf6f06f938fc))
* treat an empty environment variable as unset ([461f684](https://github.com/googleapis/kotlin-genai/commit/461f6848cc738199e534c5f9d2b8f2ac05c205f0))

## [1.1.0](https://github.com/googleapis/kotlin-genai/compare/v1.0.0...v1.1.0) (2026-09-04)


### Documentation

* document the 1.x source and binary compatibility guarantees in README ([fb23c40](https://github.com/googleapis/kotlin-genai/commit/fb23c40b577561e32f3b0de0457a8d64fd9f7365))

## [1.0.0](https://github.com/googleapis/kotlin-genai/compare/v0.5.0...v1.0.0) (2026-09-02)


### Features

* Add AudioTranscriptionConfigMode ([400a340](https://github.com/googleapis/kotlin-genai/commit/400a340bdd477956f9ea57aa7ae0cfb4135d0733))
* Add ephemeral token support ([f9f43e6](https://github.com/googleapis/kotlin-genai/commit/f9f43e6dd81ca71df3db4c14e50e72b65183a049))
* add parts and groundingMetadata accessors to GenerateContentResponse ([749a04f](https://github.com/googleapis/kotlin-genai/commit/749a04fbd2847de558e3af391dd4198d327c411f))
* Add translation_config SDK support for GEAP. ([47d53d7](https://github.com/googleapis/kotlin-genai/commit/47d53d7d4c9d7359f698bebb66036da9d84f06aa))
* Support Automatic Function Calling in the Chat session ([98b92c3](https://github.com/googleapis/kotlin-genai/commit/98b92c37aa95d40dd5b013a0f56da3f89433854f))
* support Files.registerFiles() in Kotlin SDK ([d797183](https://github.com/googleapis/kotlin-genai/commit/d797183c9941969af0f5a18db44f95f9328d39cb))


### Bug Fixes

* send role "user" when a Content has no role ([20074e3](https://github.com/googleapis/kotlin-genai/commit/20074e3ab7277291005e7145a70e6f0e6d0d7c37))
* stop the extras parser truncating URLs in generated KDoc ([4754a4f](https://github.com/googleapis/kotlin-genai/commit/4754a4f7376c836021f0cb04933abcabbe21acda))


### Documentation

* add automatic function calling examples and README section ([26f9420](https://github.com/googleapis/kotlin-genai/commit/26f942056ed89e306c865b33be041610205aa431))
* Add ephemeral token example to readme ([51b6919](https://github.com/googleapis/kotlin-genai/commit/51b6919c534649cf1137a232ba77324ee5c5668a))
* Add README update for files.registerFiles ([feff55b](https://github.com/googleapis/kotlin-genai/commit/feff55ba85b85522e9a371afd445f82e40f37bc0))
* use the gemini-flash-latest alias in examples and README ([7165e98](https://github.com/googleapis/kotlin-genai/commit/7165e98efe340a2a9fef8a860b17a4f6f1fa3e09))


### Miscellaneous Chores

* release 1.0.0 ([6c739aa](https://github.com/googleapis/kotlin-genai/commit/6c739aa11a1d07d25bd581bc67bc9561d5db0305))

## [0.5.0](https://github.com/googleapis/kotlin-genai/compare/v0.4.0...v0.5.0) (2026-08-20)


### Features

* Add `mode` enum (`VERBATIM`, `SMART`) to `AudioTranscriptionConfig` and `TranscriptionConfig`. ([b39ad39](https://github.com/googleapis/kotlin-genai/commit/b39ad39527b047f5f03e0c8195f1ccc4beb7ae2b))
* add Client.clientOptions.proxyOptions support ([434a825](https://github.com/googleapis/kotlin-genai/commit/434a825a88559c65202a242617b25d6a524b77cd))
* Add enable_data_retention to ToolParallelAiSearch, Add step_count to ReinforcementTuningHyperParameters, Add BidiGenerateContentSetup ([78b7e3b](https://github.com/googleapis/kotlin-genai/commit/78b7e3b77d63b507dd8d297e443d7a88b7838153))
* Add IDLE state to live connection status enum and mark REQUIRES_ACTION as deprecated. ([c1f6eab](https://github.com/googleapis/kotlin-genai/commit/c1f6eab43a2de83be854edc52c2a237c4d6f1a92))
* Support customHttpClient in Client configuration ([a1f0a7f](https://github.com/googleapis/kotlin-genai/commit/a1f0a7f67ffedb797f4c12402b87ce5fcf3b2bb8))


### Documentation

* Add ProxyOptions example to readme ([eaae45c](https://github.com/googleapis/kotlin-genai/commit/eaae45c7cb6feff0ce2d9ccd93fea310bbfdba59))

## [0.4.0](https://github.com/googleapis/kotlin-genai/compare/v0.3.0...v0.4.0) (2026-08-12)


### Features

* add Content.fromText for building a single text content ([a336377](https://github.com/googleapis/kotlin-genai/commit/a336377fc1f4e0e5d3924bd50983ff4804d103bc))
* add finishReason, executableCode and codeExecutionResult to GenerateContentResponse ([bcd85ca](https://github.com/googleapis/kotlin-genai/commit/bcd85cacb83de6eadcab0ffaed657783c972f6f4))
* add HTTP retry support via HttpOptions.retryOptions ([133c7ea](https://github.com/googleapis/kotlin-genai/commit/133c7ea504a18eb9134e184dbda00c2231cbb3bc))
* Add interaction_status to LiveServerContent ([eb5e572](https://github.com/googleapis/kotlin-genai/commit/eb5e5724a687f5fd62fad6bd97165e786b712284))
* Add TOO_MANY_TOOL_CALLS to FinishReason enum. ([628a067](https://github.com/googleapis/kotlin-genai/commit/628a067c0380fcd1732ca9455c34ae81ed7a5b23))
* support multi-turn chat with Chat.sendMessage ([2a07922](https://github.com/googleapis/kotlin-genai/commit/2a07922a95f01e8af1953b8cc9dceeaa96e6a865))
* support streaming chat with Chat.sendMessageStream ([e72af6d](https://github.com/googleapis/kotlin-genai/commit/e72af6d5b8ec1eee1943730a8158be3ff1b50011))


### Bug Fixes

* Add propertyOrdering auto-population for ResponseSchema and ResponseJsonSchema for Dotnet SDK ([de6e8c1](https://github.com/googleapis/kotlin-genai/commit/de6e8c155953a4a34b898cd61e1c6773d680f071))


### Documentation

* add chat examples and document the chat session in README ([c9125dd](https://github.com/googleapis/kotlin-genai/commit/c9125ddbbc4969275cc952190f8748da72b6af81))
* document the HTTP retry options ([2f8e69d](https://github.com/googleapis/kotlin-genai/commit/2f8e69de1286e4b7ee65586461cde3275e7eef97))

## [0.3.0](https://github.com/googleapis/kotlin-genai/compare/v0.2.0...v0.3.0) (2026-08-03)


### ⚠ BREAKING CHANGES

* **android:** block Client initialization with API key or credentials on Android

### Features

* [GenerateContentConfig] Add GenerationConfig.audio_transcription_config and Part.audio_transcription. ([80094fc](https://github.com/googleapis/kotlin-genai/commit/80094fc7b2c0516e5ffb6e319702393a7b859606))
* Add Batches module, methods: 'create', 'create_embeddings', 'get', 'cancel', 'list', 'delete' ([340f315](https://github.com/googleapis/kotlin-genai/commit/340f3159cab9df90d574a989abf030eb3a853b1d))
* Add countTokens and computeTokens methods ([eef2bf1](https://github.com/googleapis/kotlin-genai/commit/eef2bf15b311bee82552f7611760effec6def9de))
* Add Files module, methods: get, upload, list, download, delete ([059e99c](https://github.com/googleapis/kotlin-genai/commit/059e99c405c84ab0bc9cb684ceb0535a92f43c50))
* Add flat `language_codes` field to `AudioTranscriptionConfig`. ([055b8d5](https://github.com/googleapis/kotlin-genai/commit/055b8d531a920827a808f10dc7c0bb085dd645f2))
* Add helper methods to LiveServerMessage to quickly access text and data ([f916666](https://github.com/googleapis/kotlin-genai/commit/f916666475259c288fad04e776e160bc83c78fd7))
* Add Live API types ([bdbade2](https://github.com/googleapis/kotlin-genai/commit/bdbade26132533941e3b6c721cc7584fcdb4a2af))
* Add Models.get, Models.delete, Models.list and Models.UpdateTunedModel methods ([295daca](https://github.com/googleapis/kotlin-genai/commit/295daca465e0d4d99fabffca8fd45a9890a275bd))
* add Pager&lt;T&gt; and support Caches.list() method ([f701987](https://github.com/googleapis/kotlin-genai/commit/f701987c3cf51e26598cad90cc5da71126ee1ca1))
* Add support for Live API, including connect(), receive(), sendRealtimeInput(), sendClientContent(), and sendToolResponse() ([fe0967e](https://github.com/googleapis/kotlin-genai/commit/fe0967e041464fdf31e901aa8f28127cb1f27c7a))
* Add Tunings module, methods: get, list, cancel, tune, validate_reward ([6f9027f](https://github.com/googleapis/kotlin-genai/commit/6f9027f80d3fa71ca14c593be8728eeda4945e14))
* Allow api key + proj/location for enterprise mode ([d43ec22](https://github.com/googleapis/kotlin-genai/commit/d43ec2281942ea739f930189b5548838e9c1c538))
* Support GoogleMaps Tool grounding_types places and routing ([1a73730](https://github.com/googleapis/kotlin-genai/commit/1a73730c2bb8740203e0016b31f2116dd09107d5))
* support models.embedContent() ([9229adf](https://github.com/googleapis/kotlin-genai/commit/9229adffc546b70422786f5dbc64ebfa901fc37a))


### Bug Fixes

* **android:** block Client initialization with API key or credentials on Android ([ac6d089](https://github.com/googleapis/kotlin-genai/commit/ac6d08938f8c6a573c924c4789c031e38097cbcf))


### Documentation

* Add examples and README for Caches API ([44123b8](https://github.com/googleapis/kotlin-genai/commit/44123b894f5e68f79e110cdb4bfe69bc212f4dd3))
* Add examples for countTokens and computeTokens ([150f3f0](https://github.com/googleapis/kotlin-genai/commit/150f3f0b6c53ec924196b30d16a0613042633dd3))
* Add examples for Live API usage ([7f823d3](https://github.com/googleapis/kotlin-genai/commit/7f823d33f03fb9ddb9e64a901953ff811289ced0))
* Add readme example for computeTokens and countTokens ([f46e08a](https://github.com/googleapis/kotlin-genai/commit/f46e08a13cdb47086950825336b66ef674cec0a2))
* Add README update for Batches ([d09f97a](https://github.com/googleapis/kotlin-genai/commit/d09f97a85f991385c695bd75558d7e5d403a59f1))
* Add README update for Files ([a47d4ba](https://github.com/googleapis/kotlin-genai/commit/a47d4bae58cc1c7c5432bed9e052da0f271c4a09))
* Add README update for Models.embedContent() ([b942d4d](https://github.com/googleapis/kotlin-genai/commit/b942d4d29e2337c4b55c30a11e8a6892bde2c7c5))
* Add README update for Tunings ([af174d5](https://github.com/googleapis/kotlin-genai/commit/af174d5a0e49fcb1025b7fe0a342042026094b68))
* Add samples for models.get, models.update, models.list, and models.delete ([0db4dd9](https://github.com/googleapis/kotlin-genai/commit/0db4dd94bfad201ec0a7138160b5536d0db7980a))

## [0.2.0](https://github.com/googleapis/kotlin-genai/compare/v0.1.0...v0.2.0) (2026-07-09)


### Features

* Add response_format and Translation_config in GenerationConfig ([9480030](https://github.com/googleapis/kotlin-genai/commit/9480030a870f82cb2fbec5e25fce837050721074))
* Add support for Caches API (create, get, update, delete) ([ca71d46](https://github.com/googleapis/kotlin-genai/commit/ca71d4657037c58255c277c6b39eec4677655ac1))
* Add Tool.exa_ai_search for Gemini Enterprise API ([9480030](https://github.com/googleapis/kotlin-genai/commit/9480030a870f82cb2fbec5e25fce837050721074))
* Support labels and routingConfig in GenerateContentConfig (for Gemini Enterprise API only) ([f1587c8](https://github.com/googleapis/kotlin-genai/commit/f1587c80bc9aa3799bcb20b09105ab0bd3a216dc))
* voice consent signature types across all SDK languages. ([e0d4428](https://github.com/googleapis/kotlin-genai/commit/e0d4428cc715c2575ff1ba3204993f22707a6f56))


### Documentation

* Acknowledge that this SDK is not for mobile app usage ([a56dbf4](https://github.com/googleapis/kotlin-genai/commit/a56dbf4efbd98e383eae5ed0b37cb10d587b5c84))
* Update README with installation guide ([5c4f0d9](https://github.com/googleapis/kotlin-genai/commit/5c4f0d9b11f72c5b33097d31a7ee02c854c3f831))
