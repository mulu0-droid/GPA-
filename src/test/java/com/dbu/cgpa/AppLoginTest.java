package com.dbu.cgpa;

import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppLoginTest {

    @Test
    void savesAndVerifiesTheUsernameAndPasswordChosenDuringSetup() throws Exception {
        Preferences preferences = Preferences.userRoot()
                .node("com/dbu/cgpa/test/" + UUID.randomUUID());
        try {
            char[] password = "chosen-password".toCharArray();
            AdminCredentials.save(preferences, "my-admin", password);
            preferences.flush();

            assertTrue(AdminCredentials.isConfigured(preferences));
            assertTrue(AdminCredentials.matches(preferences, "my-admin", password));
            assertFalse(AdminCredentials.matches(preferences, "someone-else", password));
            assertFalse(AdminCredentials.matches(preferences, "my-admin", "wrong-password".toCharArray()));
        } finally {
            preferences.removeNode();
            preferences.flush();
        }
    }
}
