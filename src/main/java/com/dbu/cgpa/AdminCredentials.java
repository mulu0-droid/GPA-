package com.dbu.cgpa;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public final class AdminCredentials {
    private static final String USERNAME_KEY = "admin.username";
    private static final String SALT_KEY = "admin.password.salt";
    private static final String HASH_KEY = "admin.password.hash";
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH_BITS = 256;
    private static final int ITERATIONS = 210_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private AdminCredentials() {
    }

    public static boolean isConfigured(Preferences preferences) {
        return preferences.get(USERNAME_KEY, null) != null
                && preferences.get(SALT_KEY, null) != null
                && preferences.get(HASH_KEY, null) != null;
    }

    public static String getUsername(Preferences preferences) {
        return preferences.get(USERNAME_KEY, "");
    }

    public static void save(Preferences preferences, String username, char[] password)
            throws GeneralSecurityException, BackingStoreException {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = hash(password, salt);
        try {
            preferences.put(USERNAME_KEY, username);
            preferences.put(SALT_KEY, Base64.getEncoder().encodeToString(salt));
            preferences.put(HASH_KEY, Base64.getEncoder().encodeToString(hash));
            preferences.flush();
        } finally {
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(hash, (byte) 0);
        }
    }

    public static boolean matches(Preferences preferences, String username, char[] password)
            throws GeneralSecurityException {
        if (!isConfigured(preferences)
                || !preferences.get(USERNAME_KEY, "").equals(username)) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(preferences.get(SALT_KEY, ""));
        byte[] expectedHash = Base64.getDecoder().decode(preferences.get(HASH_KEY, ""));
        byte[] actualHash = hash(password, salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private static byte[] hash(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
