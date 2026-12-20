package io.github.hstefanov1.inspectorgadget.model;

/**
 * Why a review call failed.
 * <p>
 * The caller decides what to do for each kind.
 */
public enum FailureKind {

    // *********************
    // *** NOT RETRYABLE ***
    // *********************

    /**
     * The model rejected the request because the input is too large. Retrying the same input
     * fails again, so the file should be skipped and listed in the summary note.
     */
    TOO_LARGE,

    /**
     * Authentication, permission, billing or spending-limit problem. Retrying does not help until
     * someone fixes it. Logged as an error.
     */
    ACCESS_ERROR,

    /**
     * The provider rejected the request as invalid, for example an unknown model name. Usually a
     * configuration or code mistake, so retrying does not help. Logged as an error.
     */
    INVALID_REQUEST,

    /**
     * The provider answered, but the answer is unusable: cut off, not valid JSON, or without the
     * findings. The file must not count as reviewed. Retrying the same input usually fails again.
     */
    BAD_RESPONSE,

    // *****************
    // *** RETRYABLE ***
    // *****************

    /**
     * Still rate limited after all retries. Temporary: try again in a later iteration.
     */
    RATE_LIMITED,

    /**
     * Timeout, network error, or a server-side error (5xx, overloaded) that persisted after the
     * retries. Temporary: try again in a later iteration.
     */
    TRANSIENT,
}
