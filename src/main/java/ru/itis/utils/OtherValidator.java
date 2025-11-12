package ru.itis.utils;

public final class OtherValidator {
    public static boolean isValidFio(String fio) {
        return fio.matches("^[А-ЯЁ][а-яё]+(?:-[А-ЯЁ][а-яё]+)?\\s+[А-ЯЁ][а-яё]+(?:\\s+[А-ЯЁ][а-яё]+)?$");
    }

    public static boolean isValidDimensions(String dim) {
        return dim.matches("^\\d{1,3}[xх]\\d{1,3}[xх]\\d{1,3}$");
    }

    public static boolean isValidPhone(String phone) {
        return phone.matches("^(?:\\+7|8)\\s?\\(?\\d{3}\\)?[\\s-]?\\d{3}[\\s-]?\\d{2}[\\s-]?\\d{2}$");
    }
    private OtherValidator(){}
}
