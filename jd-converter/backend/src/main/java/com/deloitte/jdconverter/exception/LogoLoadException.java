package com.deloitte.jdconverter.exception;

public class LogoLoadException extends JdGenerationException {

    /** The path(s) that were tried before giving up. */
    private final String attemptedPath;

    public LogoLoadException(String attemptedPath, String reason) {
        super("LOGO_LOAD_FAILED",
                "Could not load Deloitte logo from [" + attemptedPath + "]: " + reason);
        this.attemptedPath = attemptedPath;
    }

    public LogoLoadException(String attemptedPath, Throwable cause) {
        super("LOGO_LOAD_FAILED",
                "Could not load Deloitte logo from [" + attemptedPath + "]: " + cause.getMessage(),
                cause);
        this.attemptedPath = attemptedPath;
    }

    public String getAttemptedPath() {
        return attemptedPath;
    }
}