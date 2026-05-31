package com.gym.common;

import org.apache.commons.codec.digest.DigestUtils;

public class PasswordUtils {
    public static String md5(String raw) {
        if (raw == null) return null;
        return DigestUtils.md5Hex(raw);
    }
    public static boolean matches(String raw, String encoded) {
        return md5(raw).equalsIgnoreCase(encoded);
    }
}
