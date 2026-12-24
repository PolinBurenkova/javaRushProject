package com.javarush.quest.service;

/**
 * Thrown when a player submits a choice that does not exist or is not available.
 */
public class InvalidChoiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidChoiceException(String message) {
        super(message);
    }
}
