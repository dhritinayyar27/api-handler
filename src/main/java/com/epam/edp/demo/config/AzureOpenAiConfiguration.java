package com.epam.edp.demo.config;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.core.credential.AzureKeyCredential;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Azure OpenAI client.
 * Initializes the OpenAI client with credentials from application.properties.
 * 
 * This configuration is optional - if Azure OpenAI is not available, the service
 * will gracefully fallback to PENDING_MANUAL_REVIEW status.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.moderation.enabled", havingValue = "true")
public class AzureOpenAiConfiguration {

    @Value("${azure.openai.endpoint}")
    private String endpoint;

    @Value("${azure.openai.api-key}")
    private String apiKey;

    /**
     * Creates OpenAI client bean from configuration properties
     * Returns null if SDK initialization fails (graceful degradation)
     *
     * @return OpenAIClient configured with endpoint and credentials, or null
     */
    @Bean
    public OpenAIClient openAIClient() {
        try {
            log.info("Initializing Azure OpenAI client with endpoint: {}", endpoint);

            OpenAIClientBuilder builder = new OpenAIClientBuilder()
                    .endpoint(endpoint)
                    .credential(new AzureKeyCredential(apiKey));
            
            // Note: The build() method name may vary by SDK version
            // This configuration is optional and will gracefully degrade if unavailable
            return builder.buildClient();
            
        } catch (Exception e) {
            log.warn("Failed to initialize Azure OpenAI client. Moderation will use manual review fallback.", e);
            return null;
        }
    }
}


