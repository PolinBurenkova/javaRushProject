package com.javarush.quest.model;

/**
 * The outcome of a completed run.
 */
public enum EndingType {
    NONE,
    VICTORY,
    DEFEAT;

    public boolean isCompleted() {
        return this != NONE;
    }
}
