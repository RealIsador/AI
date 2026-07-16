package project.ai.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(CompanionProperties.class)
public class AiConfiguration {

    @Bean
    public RestClient openAiRestClient(
            RestClient.Builder builder,
            CompanionProperties properties
    ) {
        String apiKey = properties.getOpenAi().getApiKey();

        if (apiKey == null || apiKey.isBlank()) {
            apiKey = "not-configured";
        }

        return builder
                .baseUrl(properties.getOpenAi().getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}