package com.javarush.quest.service;

/**
 * Composition root for the small application.
 */
public final class GameServices {

    public static final QuestCatalog CATALOG = new QuestCatalog();
    public static final GameEngine ENGINE = new GameEngine(CATALOG);
    public static final GameSessionService SESSION = new GameSessionService(ENGINE);

    private GameServices() {
    }
}
