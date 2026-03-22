package com.framework.base;

/**
 * PlatformType - Enum for supported platforms.
 * Used by DriverFactory to determine which driver to create.
 */
public enum PlatformType {
    ANDROID,
    IOS;

    public static PlatformType fromString(String platform) {
        if (platform == null || platform.isEmpty()) {
            return ANDROID; // default
        }
        return PlatformType.valueOf(platform.toUpperCase());
    }
}
