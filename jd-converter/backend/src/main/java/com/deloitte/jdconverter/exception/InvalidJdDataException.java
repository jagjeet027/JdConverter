package com.deloitte.jdconverter.exception;

import java.util.List;

public class InvalidJdDataException extends JdGenerationException {

    /** Individual validation failure messages collected before throwing. */
    private final List<String> violations;

    public InvalidJdDataException(String message) {
        super("INVALID_JD_DATA", message);
        this.violations = List.of(message);
    }

    public InvalidJdDataException(List<String> violations) {
        super("INVALID_JD_DATA", buildMessage(violations));
        this.violations = List.copyOf(violations);
    }

    /**
     * Returns the individual validation failure messages.
     * Useful for returning structured error bodies in REST responses.
     */
    public List<String> getViolations() {
        return violations;
    }

    private static String buildMessage(List<String> violations) {
        if (violations == null || violations.isEmpty()) {
            return "JD data is invalid.";
        }
        StringBuilder sb = new StringBuilder("JD data validation failed with ")
                .append(violations.size())
                .append(" violation(s): ");
        for (int i = 0; i < violations.size(); i++) {
            if (i > 0) sb.append("; ");
            sb.append(violations.get(i));
        }
        return sb.toString();
    }
}
