package com.deloitte.jdconverter.exception;
public class PageHeaderException extends JdGenerationException {

    public PageHeaderException(Throwable cause) {
        super("PAGE_HEADER_FAILED",
                "Failed to create the document page header: " + cause.getMessage(),
                cause);
    }

    public PageHeaderException(String detail, Throwable cause) {
        super("PAGE_HEADER_FAILED",
                "Failed to create the document page header – " + detail + ": " + cause.getMessage(),
                cause);
    }
}