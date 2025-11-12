package ru.itis.utils;

import java.util.regex.Pattern;

public final class EmailValidator {

    private static final String EMAIL_REGEX = "([a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+\\.[a-zA-Z]+)";

    private EmailValidator(){}

    public static boolean validateEmail(String email){
        return Pattern.matches(EMAIL_REGEX, email);
    }
}
