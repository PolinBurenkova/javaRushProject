package com.javarush.quest.service;

import com.javarush.quest.model.GameState;

import javax.servlet.http.HttpSession;
import java.util.Objects;

/**
 * Keeps the current game in the HTTP session. The player name and the number
 * of completed runs survive a restart, so both values really live in the
 * session rather than in request parameters.
 */
public final class GameSessionService {

    public static final String GAME_ATTRIBUTE = "game";

    private final GameEngine engine;

    public GameSessionService(GameEngine engine) {
        this.engine = Objects.requireNonNull(engine, "engine");
    }

    public GameState getGame(HttpSession session) {
        Object value = session.getAttribute(GAME_ATTRIBUTE);
        return value instanceof GameState ? (GameState) value : null;
    }

    public GameState startNewGame(HttpSession session, String rawPlayerName) {
        String playerName = NameValidator.normalize(rawPlayerName);
        GameState previous = getGame(session);
        int completed = previous == null ? 0 : previous.getGamesCompleted();
        GameState game = engine.startGame(playerName, completed);
        session.setAttribute(GAME_ATTRIBUTE, game);
        return game;
    }

    public GameState restart(HttpSession session) {
        GameState previous = requireGame(session);
        GameState game = engine.startGame(previous.getPlayerName(), previous.getGamesCompleted());
        session.setAttribute(GAME_ATTRIBUTE, game);
        return game;
    }

    public GameState choose(HttpSession session, String choiceId) {
        GameState game = requireGame(session);
        engine.choose(game, choiceId);
        // Writing the mutated object back also helps containers that replicate
        // session attributes between nodes.
        session.setAttribute(GAME_ATTRIBUTE, game);
        return game;
    }

    public GameState requireGame(HttpSession session) {
        GameState game = getGame(session);
        if (game == null) {
            throw new IllegalStateException("В сессии нет активной игры.");
        }
        return game;
    }
}
