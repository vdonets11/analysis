package sandbox.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.models.messages.{MessageCreateParams, Model}


class AnthropicLLMClient(
  private val client: AnthropicClient
) extends LLMClient {

  def execute(jsonSchema: String, message: String): String = {
    val params = MessageCreateParams.builder()
                                    .model(Model.CLAUDE_OPUS_4_5)
                                    .maxTokens(1024L * 8)
                                    .addAssistantMessage(
                                      f"""
                                         |Respond using raw JSON.
                                         |
                                         |Do not include any other characters outside of the JSON object body.
                                         |
                                         |Use following json schema for each response:
                                         |$jsonSchema
                                         |
                                         |""".stripMargin
                                    )
                                    .addUserMessage(message)
                                    .build()
    val resp   = client.messages().create(params)
    return resp.content().get(0).text().get().text()
  }

}
