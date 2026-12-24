package com.javarush.quest.service;

import com.javarush.quest.model.Choice;
import com.javarush.quest.model.GameState;
import com.javarush.quest.model.QuestNode;

import java.util.List;
import java.util.Objects;

/**
 * Applies quest rules to a {@link GameState}. The engine is stateless, so one
 * instance can safely serve many sessions.
 */
public final class GameEngine {

    private final QuestCatalog catalog;

    public GameEngine(QuestCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public GameState startGame(String playerName, int gamesCompleted) {
        if (gamesCompleted < 0) {
            throw new IllegalArgumentException("gamesCompleted must not be negative");
        }
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("playerName must not be blank");
        }
        GameState state = new GameState(playerName.trim(), QuestCatalog.START_NODE, gamesCompleted);
        state.addHistory(catalog.getNode(QuestCatalog.START_NODE).getTitle());
        return state;
    }

    /**
     * Applies a choice and returns it. The method is deliberately strict:
     * a client cannot jump to an arbitrary node or use a hidden answer.
     */
    public Choice choose(GameState state, String choiceId) {
        Objects.requireNonNull(state, "state");
        if (state.isFinished()) {
            throw new InvalidChoiceException("The game is already finished");
        }
        if (choiceId == null || choiceId.trim().isEmpty()) {
            throw new InvalidChoiceException("Choice id must not be blank");
        }

        QuestNode current = catalog.getNode(state);
        Choice selected = findChoice(current, choiceId);
        if (selected == null) {
            throw new InvalidChoiceException("Unknown choice: " + choiceId);
        }
        if (!selected.isAvailable(state.getFlags())) {
            throw new InvalidChoiceException("Choice is not available yet: " + choiceId);
        }

        if (selected.getGrantedFlag() != null) {
            state.addFlag(selected.getGrantedFlag());
        }

        QuestNode target = catalog.getNode(selected.getTargetNodeId());
        state.setCurrentNodeId(target.getId());
        state.incrementMoves();
        state.addHistory(target.getTitle());

        if (target.isEnding()) {
            state.setEndingType(target.getEndingType());
            state.setGamesCompleted(state.getGamesCompleted() + 1);
        }
        return selected;
    }

    public QuestNode getCurrentNode(GameState state) {
        return catalog.getNode(state);
    }

    public List<Choice> getAvailableChoices(GameState state) {
        return catalog.getAvailableChoices(state);
    }

    private Choice findChoice(QuestNode node, String choiceId) {
        for (Choice choice : node.getChoices()) {
            if (choice.getId().equals(choiceId)) {
                return choice;
            }
        }
        return null;
    }
}
