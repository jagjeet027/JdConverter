package com.deloitte.jdconverter.exception;

import com.deloitte.jdconverter.exception.InvalidJdDataException;
import com.deloitte.jdconverter.model.JdData;

import java.util.ArrayList;
import java.util.List;

public class JdDataValidator {

    private JdDataValidator() { /* utility class – no instances */ }

    /**
     * Validates {@code data} and throws {@link InvalidJdDataException} if
     * any hard requirement is violated.
     *
     * @param data the JdData to validate; may be {@code null}
     * @throws InvalidJdDataException if validation fails
     */
    public static void validate(JdData data) {
        // ── Null guard ────────────────────────────────────────────────────────
        if (data == null) {
            throw new InvalidJdDataException("JdData must not be null. "
                    + "Ensure the AI parsing step completed successfully before calling the generator.");
        }

        List<String> violations = new ArrayList<>();

        // ── Hard: roleTitle required ──────────────────────────────────────────
        if (isBlank(data.getRoleTitle())) {
            violations.add("'roleTitle' is required but was blank or null. "
                    + "The role title appears in the document header, work profile, and role heading.");
        }

        // ── Throw if any hard violations found ────────────────────────────────
        if (!violations.isEmpty()) {
            throw new InvalidJdDataException(violations);
        }

        // ── Soft: log warnings for missing optional-but-expected fields ───────
        logWarnIfBlank("teamDescription",  data.getTeamDescription(),
                "The Team section will use a generic fallback description.");
        logWarnIfBlank("roleDescription",  data.getRoleDescription(),
                "The work profile body paragraph will be omitted.");
        logWarnIfEmpty("responsibilities", data.getResponsibilities(),
                "The Key Responsibilities section will be empty.");
        logWarnIfEmpty("desiredQualifications", data.getDesiredQualifications(),
                "The 'As a prospective candidate' section will be empty.");
        logWarnIfBlank("experience",  data.getExperience(),
                "The experience bullet in Desired Qualifications will be omitted.");
        logWarnIfBlank("education",   data.getEducation(),
                "The education bullet in Desired Qualifications will be omitted.");
        logWarnIfBlank("location",    data.getLocation(),
                "Location will default to 'PAN India'.");
        logWarnIfBlank("wayOfWorking", data.getWayOfWorking(),
                "Way of working will default to 'Hybrid'.");
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static void logWarnIfBlank(String field, String value, String impact) {
        if (isBlank(value)) {
            System.out.printf("[JdDataValidator] WARNING: '%s' is blank. %s%n", field, impact);
        }
    }

    private static void logWarnIfEmpty(String field, List<String> list, String impact) {
        if (list == null || list.isEmpty()) {
            System.out.printf("[JdDataValidator] WARNING: '%s' is empty. %s%n", field, impact);
        }
    }
}