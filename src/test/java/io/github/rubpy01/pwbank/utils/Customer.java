package io.github.rubpy01.pwbank.utils;

/** Immutable, fictional customer used to register a new user. */
public record Customer(String firstName, String lastName, String street, String city, String state,
                       String zipCode, String phone, String ssn, String username, String password) {
}
