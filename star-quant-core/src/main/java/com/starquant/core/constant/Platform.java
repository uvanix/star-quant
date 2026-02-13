package com.starquant.core.constant;

public enum Platform {

    UNKNOWN,
    WINDOWS,
    LINUX,
    MAC_OS,
    ;

    public static Platform current() {
        String sysName = System.getProperties().getProperty("os.name").toUpperCase();
        if (sysName.contains("WINDOWS")) {
            return WINDOWS;
        }
        if (sysName.contains("LINUX")) {
            return LINUX;
        }
        if (sysName.contains("MAC")) {
            return MAC_OS;
        }
        return UNKNOWN;
    }
}
