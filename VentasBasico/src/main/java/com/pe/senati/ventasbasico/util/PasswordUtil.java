package com.pe.senati.ventasbasico.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt());
    }

    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null || stored.isBlank()) {
            return false;
        }
        if (!isBcryptHash(stored)) {
            return false;
        }
        try {
            return BCrypt.checkpw(plain, stored);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static boolean isBcryptHash(String stored) {
        return stored.startsWith("$2a$")
                || stored.startsWith("$2b$")
                || stored.startsWith("$2y$");
    }
}
