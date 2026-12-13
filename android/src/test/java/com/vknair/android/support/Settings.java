package com.vknair.android.support;

/** Test settings from -Dname (Gradle -Pname) or the NAME environment variable. */
public final class Settings {
    private Settings() {
    }

    public static String get(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase());
        }
        return value == null || value.isBlank() ? fallback : value;
    }
}
