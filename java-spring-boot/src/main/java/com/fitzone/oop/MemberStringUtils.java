package com.fitzone.oop;

/**
 * Demonstrates String handling, validation, and character iteration
 * (BCSOO307 Part A-3 & Part B-6) in the FITZONE member onboarding context.
 */
public class MemberStringUtils {

    private MemberStringUtils() {
    }

    public static String extractFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String trimmed = fullName.trim();
        int spaceIdx = trimmed.indexOf(' ');
        return spaceIdx > 0 ? trimmed.substring(0, spaceIdx) : trimmed;
    }

    public static String extractLastName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String trimmed = fullName.trim();
        int spaceIdx = trimmed.lastIndexOf(' ');
        return spaceIdx > 0 ? trimmed.substring(spaceIdx + 1) : "";
    }

    public static boolean isValidEmailDomain(String email) {
        if (email == null) {
            return false;
        }
        String lower = email.trim().toLowerCase();
        return lower.contains("@") && (
                lower.endsWith("@gmail.com")
                || lower.endsWith("@yahoo.com")
                || lower.endsWith("@fitzone.local")
                || lower.endsWith("@vvce.ac.in")
        );
    }

    public static String toHandleFormat(String fullName) {
        if (fullName == null) {
            return "";
        }
        return fullName.trim().replace(" ", "_");
    }

    public static String toUpperCaseName(String fullName) {
        return fullName == null ? "" : fullName.toUpperCase();
    }

    public static String toLowerCaseName(String fullName) {
        return fullName == null ? "" : fullName.toLowerCase();
    }

    public static int countVowels(String text) {
        if (text == null) {
            return 0;
        }
        int count = 0;
        String lower = text.toLowerCase();
        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if ("aeiou".indexOf(ch) != -1) {
                count++;
            }
        }
        return count;
    }
}
