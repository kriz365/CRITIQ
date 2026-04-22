package com.critiq.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    public static boolean verify(String plainTextPassword, String hashedPassword) {
        return hashedPassword != null && BCrypt.checkpw(plainTextPassword, hashedPassword);
    }
}
