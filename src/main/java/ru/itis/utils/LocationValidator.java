package ru.itis.utils;

import java.util.regex.Pattern;

public final class LocationValidator {
    private static final String addressRegex =
            "^(?:г\\.|н\\.п\\.) [А-ЯЁ][а-яё]+(?: [А-ЯЁ][а-яё]+)*, (?:ул\\.|пр-т\\.|пер\\.) [А-ЯЁ][а-яё]+(?: [А-ЯЁ][а-яё]+)*, \\d+(?:/\\d+)?(?: к\\.\\d+)?$";


    private LocationValidator(){}

    public static boolean validateLocation(String location){
        return Pattern.matches(addressRegex, location);
    }
}
