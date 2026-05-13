package sandbox.ai

import com.anthropic.client.okhttp.AnthropicOkHttpClient

/**
 * Client that performs analysis of transcripts
 */
trait LLMClient {

  /**
   * Executes a message to the LLM
   *
   * @param jsonSchema expected response schema
   * @param message    raw message
   * @return
   */
  def execute(jsonSchema: String, message: String): String
}

object LLMClient {

  lazy val default: LLMClient = {
    new AnthropicLLMClient(AnthropicOkHttpClient.fromEnv())
  }
}