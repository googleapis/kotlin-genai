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

package com.google.genai.kotlin

import com.google.genai.kotlin.types.ActivityEnd
import com.google.genai.kotlin.types.ActivityStart
import com.google.genai.kotlin.types.Blob
import com.google.genai.kotlin.types.Content
import com.google.genai.kotlin.types.FunctionResponse
import com.google.genai.kotlin.types.LiveClientContent
import com.google.genai.kotlin.types.LiveClientContextUpdate
import com.google.genai.kotlin.types.LiveClientMessage
import com.google.genai.kotlin.types.LiveClientRealtimeInput
import com.google.genai.kotlin.types.LiveClientToolResponse
import com.google.genai.kotlin.types.LiveConnectConfig
import com.google.genai.kotlin.types.LiveServerMessage
import com.google.genai.kotlin.types.Modality
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readBytes
import io.ktor.websocket.readText
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** The Live API client for establishing WebSocket connections to Gemini models. */
class Live internal constructor(private val apiClient: ApiClient) {

  /**
   * Connects to the Live API and establishes a WebSocket session.
   *
   * @param model The model to connect to (e.g. "gemini-3.1-flash-live-preview").
   * @param config Optional [LiveConnectConfig] for connection configuration.
   * @return A [LiveSession] representing the active connection.
   */
  suspend fun connect(model: String, config: LiveConnectConfig? = null): LiveSession {
    var transformedModel = Transformers.tModel(apiClient, model)
    if (
      apiClient.enterprise && apiClient.apiKey == null && !transformedModel.startsWith("projects/")
    ) {
      val project = apiClient.project
      val location = apiClient.location
      if (project != null && location != null) {
        transformedModel = "projects/$project/locations/$location/$transformedModel"
      } else if (!apiClient.isGatewayMode) {
        if (project == null) {
          throw IllegalStateException("project is required for Gemini platform Live sessions.")
        }
        throw IllegalStateException("location is required for Gemini platform Live sessions.")
      }
    }
    val session = apiClient.openWebSocketSession(config?.httpOptions)
    val liveSession = LiveSession(session, apiClient)

    // Close the session if an exception is thrown during setup.
    try {
      // Perform initial setup
      val configMap = config?.let { Common.dataClassToMap(it) } ?: mutableMapOf()
      // Fallback to Audio modality if not specified by users. This aligns with the Python SDK
      // behavior.
      if (!configMap.containsKey("responseModalities")) {
        configMap["responseModalities"] = listOf(Modality.AUDIO.value)
      }
      val messageMap =
        mutableMapOf<String, Any?>("setup" to mutableMapOf("model" to transformedModel))

      if (apiClient.enterprise) {
        LiveConverters.liveConnectConfigToVertex(configMap, messageMap).let {}
      } else {
        LiveConverters.liveConnectConfigToMldev(configMap, messageMap).let {}
      }

      liveSession.send(Common.mapToDataClass<LiveClientMessage>(messageMap))
    } catch (e: Throwable) {
      liveSession.close()
      throw e
    }

    return liveSession
  }
}

/** Represents an active WebSocket session with the Live API. */
class LiveSession
internal constructor(
  private val session: DefaultClientWebSocketSession,
  private val apiClient: ApiClient,
) : AutoCloseable {

  /**
   * Receives a flow of messages from the server.
   *
   * @return A [Flow] of [LiveServerMessage] objects.
   * @throws GenAiApiException if the connection is closed abnormally.
   */
  fun receive(): Flow<LiveServerMessage> = flow {
    // emit() stays outside the guard: an exception from the collector is not a connection
    // failure, and awaiting closeReason while the socket is open never returns.
    val frames = session.incoming.iterator()
    while (true) {
      val frame =
        try {
          if (!frames.hasNext()) break
          frames.next()
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          throw abnormalCloseOrNull() ?: e
        }

      val jsonStr =
        when (frame) {
          is Frame.Text -> frame.readText()
          is Frame.Binary -> frame.readBytes().decodeToString()
          else -> continue
        }
      val responseMap = Common.jsonStringToMap(jsonStr)
      val convertedMap =
        if (apiClient.enterprise) {
          LiveConverters.liveServerMessageFromVertex(responseMap, null)
        } else {
          LiveConverters.liveServerMessageFromMldev(responseMap, null)
        }
      emit(Common.mapToDataClass<LiveServerMessage>(convertedMap))
    }
    abnormalCloseOrNull()?.let { throw it }
  }

  /** The exception describing an abnormal close, or null if the session closed normally. */
  private suspend fun abnormalCloseOrNull(): GenAiApiException? {
    val reason = session.closeReason.await() ?: return null
    if (reason.code == CloseReason.Codes.NORMAL.code) return null
    return GenAiApiException(reason.code.toInt(), "ConnectionClosed", reason.message)
  }

  /** Sends a generic [LiveClientMessage] to the server. */
  internal suspend fun send(message: LiveClientMessage) {
    val parameterMap = Common.dataClassToMap(message)
    val convertedMap =
      if (apiClient.enterprise) {
        LiveConverters.liveClientMessageToVertex(parameterMap, null)
      } else {
        LiveConverters.liveClientMessageToMldev(parameterMap, null)
      }
    val jsonStr = Common.mapToJsonObject(convertedMap).toString()
    session.send(Frame.Text(jsonStr))
  }

  /**
   * Sends standard client content (text, blobs) to the model.
   *
   * @param turns The client content to send.
   * @param turnComplete Indicates whether the turn is complete. Defaults to true.
   */
  suspend fun sendClientContent(turns: List<Content>? = null, turnComplete: Boolean = true) {
    val message =
      LiveClientMessage(
        clientContent = LiveClientContent(turns = turns, turnComplete = turnComplete)
      )
    send(message)
  }

  /**
   * Sends real-time input (audio, video, etc.) to the model.
   *
   * Exactly one of the parameters should be set.
   *
   * @param audio A [Blob] containing audio data to send.
   * @param audioStreamEnd A boolean flag indicating the end of an audio stream.
   * @param video A [Blob] containing video data to send.
   * @param text A string containing text to send.
   * @param activityStart An [ActivityStart] indicator to signify the beginning of an activity.
   * @param activityEnd An [ActivityEnd] indicator to signify the conclusion of an activity.
   */
  suspend fun sendRealtimeInput(
    audio: Blob? = null,
    audioStreamEnd: Boolean? = null,
    video: Blob? = null,
    text: String? = null,
    activityStart: ActivityStart? = null,
    activityEnd: ActivityEnd? = null,
  ) {
    val nonNullFields =
      listOfNotNull(audio, audioStreamEnd, video, text, activityStart, activityEnd).size
    require(nonNullFields == 1) {
      "Exactly one of the parameters (audio, audioStreamEnd, video, text, activityStart, activityEnd) must be set."
    }
    val input =
      LiveClientRealtimeInput(
        audio = audio,
        audioStreamEnd = audioStreamEnd,
        video = video,
        text = text,
        activityStart = activityStart,
        activityEnd = activityEnd,
      )
    // Matches Python: the send-parameters converter accepts audioStreamEnd on both backends.
    val parameterMap = Common.dataClassToMap(input)
    val convertedMap =
      if (apiClient.enterprise) {
        LiveConverters.liveSendRealtimeInputParametersToVertex(parameterMap, null)
      } else {
        LiveConverters.liveSendRealtimeInputParametersToMldev(parameterMap, null)
      }
    val jsonStr = Common.mapToJsonObject(mapOf("realtimeInput" to convertedMap)).toString()
    session.send(Frame.Text(jsonStr))
  }

  /**
   * Sends a tool response to the model after executing a tool call.
   *
   * @param functionResponses A list of [FunctionResponse] to send.
   */
  suspend fun sendToolResponse(functionResponses: List<FunctionResponse>) {
    for (functionResponse in functionResponses) {
      requireNotNull(functionResponse.id) {
        "The 'id' field in FunctionResponse must be populated."
      }
    }
    val response = LiveClientToolResponse(functionResponses = functionResponses)
    val message = LiveClientMessage(toolResponse = response)
    send(message)
  }

  /**
   * Sends a tool response to the model after executing a tool call.
   *
   * @param functionResponse A [FunctionResponse] to send.
   */
  suspend fun sendToolResponse(functionResponse: FunctionResponse) {
    sendToolResponse(listOf(functionResponse))
  }

  /**
   * Sends a context update to the model.
   *
   * @param contextUpdate A [LiveClientContextUpdate] to send.
   */
  suspend fun sendContextUpdate(contextUpdate: LiveClientContextUpdate) {
    val message = LiveClientMessage(contextUpdate = contextUpdate)
    send(message)
  }

  /**
   * Forcefully closes the WebSocket session synchronously.
   *
   * This method abruptly cancels the connection without a proper WebSocket close handshake. It is
   * provided to satisfy the [AutoCloseable] interface. For a clean, graceful shutdown, prefer using
   * the suspending [closeSession] method.
   */
  override fun close() {
    session.cancel()
  }

  /**
   * Gracefully closes the WebSocket session.
   *
   * This is a suspending method that performs a proper WebSocket closing handshake, ensuring the
   * server is notified that the connection is ending cleanly.
   */
  suspend fun closeSession() {
    session.close()
  }
}
