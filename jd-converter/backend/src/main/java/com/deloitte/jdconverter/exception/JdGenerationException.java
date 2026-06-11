package com.deloitte.jdconverter.exception;

public class JdGenerationException extends RuntimeException {

    private final String errorCode;

    public JdGenerationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public JdGenerationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Short machine-readable code useful for logging and API responses.
     * e.g. "INVALID_JD_DATA", "LOGO_LOAD_FAILED", "DOCUMENT_BUILD_ERROR"
     */
    public String getErrorCode() {
        return errorCode;
    }
}
