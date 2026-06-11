package com.deloitte.jdconverter.exception;

public class NumberingSetupException extends JdGenerationException {

    public NumberingSetupException(Throwable cause) {
        super("NUMBERING_SETUP_FAILED",
                "Failed to set up OOXML bullet numbering in the document: " + cause.getMessage(),
                cause);
    }

    public NumberingSetupException(String detail) {
        super("NUMBERING_SETUP_FAILED",
                "Failed to set up OOXML bullet numbering in the document: " + detail);
    }
}
