package project.ai.provider;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import project.ai.config.CompanionProperties;
import project.ai.exception.AiProviderException;
import project.ai.model.ChatMessage;
import project.ai.model.MessageRole;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiProvider implements AiProvider {

    private final RestClient restClient;
    private final CompanionProperties properties;

    public OpenAiProvider(
            RestClient openAiRestClient,
            CompanionProperties properties
    ) {
        this.restClient = openAiRestClient;
        this.properties = properties;
    }

    @Override
    public String generateResponse(
            String systemPrompt,
            List<ChatMessage> conversationHistory
    ) {
        validateConfiguration();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", properties.getOpenAi().getModel());
        requestBody.put("instructions", systemPrompt);
        requestBody.put("input", createInputMessages(conversationHistory));
        requestBody.put(
                "max_output_tokens",
                properties.getOpenAi().getMaximumOutputTokens()
        );

        try {
            OpenAiResponse response = restClient.post()
                    .uri("/v1/responses")
                    .body(requestBody)
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            (request, errorResponse) -> {
                                throw new AiProviderException(
                                        "OpenAI returned HTTP status "
                                                + errorResponse.getStatusCode()
                                );
                            }
                    )
                    .body(OpenAiResponse.class);

            String outputText = extractOutputText(response);

            if (outputText == null || outputText.isBlank()) {
                throw new AiProviderException(
                        "The AI provider returned an empty response."
                );
            }

            return outputText.trim();

        } catch (AiProviderException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new AiProviderException(
                    "Could not communicate with the AI provider.",
                    exception
            );
        }
    }

    private List<Map<String, Object>> createInputMessages(
            List<ChatMessage> conversationHistory
    ) {
        List<Map<String, Object>> input = new ArrayList<>();

        for (ChatMessage message : conversationHistory) {
            Map<String, Object> inputMessage = new LinkedHashMap<>();

            inputMessage.put(
                    "role",
                    message.role() == MessageRole.USER
                            ? "user"
                            : "assistant"
            );

            inputMessage.put("content", message.content());
            input.add(inputMessage);
        }

        return input;
    }

    private String extractOutputText(OpenAiResponse response) {
        if (response == null || response.output() == null) {
            return null;
        }

        StringBuilder result = new StringBuilder();

        for (OpenAiOutput output : response.output()) {
            if (output.content() == null) {
                continue;
            }

            for (OpenAiContent content : output.content()) {
                if ("output_text".equals(content.type())
                        && content.text() != null) {

                    if (!result.isEmpty()) {
                        result.append(System.lineSeparator());
                    }

                    result.append(content.text());
                }
            }
        }

        return result.toString();
    }

    private void validateConfiguration() {
        String apiKey = properties.getOpenAi().getApiKey();

        if (apiKey == null || apiKey.isBlank()) {
            throw new AiProviderException(
                    "OPENAI_API_KEY has not been configured."
            );
        }
    }

    private record OpenAiResponse(
            List<OpenAiOutput> output
    ) {
    }

    private record OpenAiOutput(
            String type,
            List<OpenAiContent> content
    ) {
    }

    private record OpenAiContent(
            String type,
            String text
    ) {
    }
}