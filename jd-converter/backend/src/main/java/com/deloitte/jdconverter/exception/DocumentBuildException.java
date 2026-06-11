package com.deloitte.jdconverter.exception;

public class DocumentBuildException extends JdGenerationException {

    /** Logical section of the document that was being built (e.g. "numbering setup"). */
    private final String section;

    public DocumentBuildException(String section, Throwable cause) {
        super("DOCUMENT_BUILD_ERROR",
                "Failed to build document section [" + section + "]: " + cause.getMessage(),
                cause);
        this.section = section;
    }

    public DocumentBuildException(String section, String detail) {
        super("DOCUMENT_BUILD_ERROR",
                "Failed to build document section [" + section + "]: " + detail);
        this.section = section;
    }

    public DocumentBuildException(String section, String detail, Throwable cause) {
        super("DOCUMENT_BUILD_ERROR",
                "Failed to build document section [" + section + "]: " + detail,
                cause);
        this.section = section;
    }

    /**
     * The logical section of the document that was being built when the failure occurred.
     * Examples: "page setup", "numbering", "page header", "tagline", "The Team",
     *           "Key Responsibilities", "footer", "serialization".
     */
    public String getSection() {
        return section;
    }
}