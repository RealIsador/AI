package project.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "companion")
public class CompanionProperties {

    private String name = "Astra";
    private String userTitle = "Captain";
    private int maximumHistoryMessages = 20;

    private final OpenAi openAi = new OpenAi();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserTitle() {
        return userTitle;
    }

    public void setUserTitle(String userTitle) {
        this.userTitle = userTitle;
    }

    public int getMaximumHistoryMessages() {
        return maximumHistoryMessages;
    }

    public void setMaximumHistoryMessages(int maximumHistoryMessages) {
        this.maximumHistoryMessages = maximumHistoryMessages;
    }

    public OpenAi getOpenAi() {
        return openAi;
    }

    public static class OpenAi {

        private String apiKey;
        private String model = "gpt-5-mini";
        private String baseUrl = "https://api.openai.com";
        private int maximumOutputTokens = 1000;

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getMaximumOutputTokens() {
            return maximumOutputTokens;
        }

        public void setMaximumOutputTokens(int maximumOutputTokens) {
            this.maximumOutputTokens = maximumOutputTokens;
        }
    }
}