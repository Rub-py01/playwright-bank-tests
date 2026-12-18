package io.github.rubpy01.pwbank.utils;

import java.util.UUID;

/**
 * Builds unique, fictional data. The demo bank is public and shared, so fixed usernames can already
 * be taken by someone else: every name that must NOT exist (or must be new) gets a random suffix.
 */
public final class TestData {

    private static final String PASSWORD = "Passw0rd!";

    private TestData() {
    }

    public static String unique(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public static Customer newCustomer() {
        return new Customer("Alex", "Tester", "100 Main Street", "Charlotte", "NC", "28202",
                "7045550123", "123-45-6789", unique("pw"), PASSWORD);
    }
}
