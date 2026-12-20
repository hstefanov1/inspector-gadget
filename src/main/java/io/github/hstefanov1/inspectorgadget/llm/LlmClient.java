package io.github.hstefanov1.inspectorgadget.llm;

/**
 * Sends one file's diff to a language model and returns the review findings.
 * <p>
 * Problems with the provider or the network are returned as {@link LlmResult.Failure}, not thrown.
 * <p>
 * <b>NOTE:</b> For future clients, LangChain4j might be a good fit.
 */
public interface LlmClient {

    /**
     * Reviews one file. Blocks until the call finishes.
     */
    LlmResult review(LlmRequest request);
}
