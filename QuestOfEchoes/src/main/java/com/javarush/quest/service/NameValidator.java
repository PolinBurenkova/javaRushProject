package com.javarush.quest.service;

import java.util.regex.Pattern;

/**
 * Normalizes and validates a player's display name.
 */
public final class NameValidator {

    private static final int MIN_CODE_POINTS = 2;
    private static final int MAX_CODE_POINTS = 30;
    private static final Pattern ALLOWED = Pattern.compile("[\\p{L}\\p{N} .'\\-]+");
    private static final Pattern HAS_LETTER = Pattern.compile(".*\\p{L}.*");

    private NameValidator() {
    }

    public static String normalize(String rawName) {
        if (rawName == null) {
            throw new IllegalArgumentException("Введите имя.");
        }
        String name = rawName.replace('\u00A0', ' ').trim().replaceAll("\\s+", " ");
        int codePoints = name.codePointCount(0, name.length());
        if (codePoints < MIN_CODE_POINTS) {
            throw new IllegalArgumentException("Имя должно содержать хотя бы 2 символа.");
        }
        if (codePoints > MAX_CODE_POINTS) {
            throw new IllegalArgumentException("Имя не должно быть длиннее 30 символов.");
        }
        if (!HAS_LETTER.matcher(name).matches()) {
            throw new IllegalArgumentException("Имя должно содержать хотя бы одну букву.");
        }
        if (!ALLOWED.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    "Имя может содержать только буквы, цифры, пробелы, дефис, апостроф и точку.");
        }
        return name;
    }
}
