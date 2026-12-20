package io.github.hstefanov1.inspectorgadget.llm;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

import java.time.Duration;

/**
 * The {@code inspector-gadget.llm} section of the configuration file.
 */
@ConfigMapping(prefix = "inspector-gadget.llm")
public interface LlmConfig {

    /**
     * Which provider to use. Only {@code anthropic} is implemented.
     */
    @WithDefault("anthropic")
    String provider();

    @WithDefault("claude-sonnet-5-5")
    String model();

    /**
     * Name of the environment variable that holds the API key. The key itself is never in the file.
     */
    @WithDefault("ANTHROPIC_API_KEY")
    String apiKeyEnv();

    /**
     * How long to wait for one response.
     */
    @WithDefault("120s")
    Duration timeout();

    /**
     * How many times to retry after a 429 or a server error (so up to this plus one calls).
     */
    @WithDefault("3")
    int maxRetries();

    /**
     * Upper limit for the length of the model's answer, in tokens.
     */
    @WithDefault("8192")
    int maxOutputTokens();

    /**
     * Base URL of the API. Only changed in tests.
     */
    @WithDefault("https://api.anthropic.com")
    String baseUrl();
}
