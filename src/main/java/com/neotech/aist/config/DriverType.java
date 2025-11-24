package com.neotech.aist.config;

/**
 * Supported browser types for UI execution.
 */
public enum DriverType {
    CHROME,
    FIREFOX,
    EDGE;

    public static DriverType from(String value) {
        if (value == null || value.isBlank()) {
            return CHROME;
        }
        try {
            return DriverType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return CHROME;
        }
    }
}
