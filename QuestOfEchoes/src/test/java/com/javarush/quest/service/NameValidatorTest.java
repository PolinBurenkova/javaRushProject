package com.javarush.quest.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NameValidatorTest {

    @Test
    void trimsAndCollapsesWhitespace() {
        assertEquals("Арина Ветрова", NameValidator.normalize("  Арина \t  Ветрова  "));
    }

    @Test
    void acceptsCyrillicLettersDigitsAndAllowedPunctuation() {
        assertEquals("Анна-Мария О'Нил 2", NameValidator.normalize("Анна-Мария О'Нил 2"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "A", "12345", "<script>"})
    void rejectsInvalidNames(String rawName) {
        assertThrows(IllegalArgumentException.class, () -> NameValidator.normalize(rawName));
    }

    @Test
    void rejectsNamesLongerThanThirtyCharacters() {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 31; i++) {
            name.append('а');
        }

        assertThrows(IllegalArgumentException.class, () -> NameValidator.normalize(name.toString()));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> NameValidator.normalize(null));
    }
}
