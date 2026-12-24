package com.javarush.quest.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Mutable state of one run. The object is stored in the HTTP session.
 */
public final class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_HISTORY_SIZE = 12;

    private final String playerName;
    private String currentNodeId;
    private final Set<String> flags = new LinkedHashSet<>();
    private final List<String> history = new ArrayList<>();
    private int moves;
    private int gamesCompleted;
    private EndingType endingType = EndingType.NONE;

    public GameState(String playerName, String currentNodeId, int gamesCompleted) {
        this.playerName = Objects.requireNonNull(playerName, "playerName");
        this.currentNodeId = Objects.requireNonNull(currentNodeId, "currentNodeId");
        this.gamesCompleted = gamesCompleted;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getCurrentNodeId() {
        return currentNodeId;
    }

    public void setCurrentNodeId(String currentNodeId) {
        this.currentNodeId = Objects.requireNonNull(currentNodeId, "currentNodeId");
    }

    public Set<String> getFlags() {
        return Collections.unmodifiableSet(flags);
    }

    public int getFlagCount() {
        return flags.size();
    }

    public void addFlag(String flag) {
        if (flag != null && !flag.isEmpty()) {
            flags.add(flag);
        }
    }

    public boolean hasFlag(String flag) {
        return flags.contains(flag);
    }

    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void addHistory(String nodeTitle) {
        history.add(nodeTitle);
        if (history.size() > MAX_HISTORY_SIZE) {
            history.remove(0);
        }
    }

    public int getMoves() {
        return moves;
    }

    public void incrementMoves() {
        moves++;
    }

    public int getGamesCompleted() {
        return gamesCompleted;
    }

    public void setGamesCompleted(int gamesCompleted) {
        this.gamesCompleted = gamesCompleted;
    }

    public EndingType getEndingType() {
        return endingType;
    }

    public void setEndingType(EndingType endingType) {
        this.endingType = Objects.requireNonNull(endingType, "endingType");
    }

    public boolean isFinished() {
        return endingType.isCompleted();
    }
}
