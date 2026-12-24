package com.javarush.quest.service;

import com.javarush.quest.model.Choice;
import com.javarush.quest.model.EndingType;
import com.javarush.quest.model.GameState;
import com.javarush.quest.model.QuestNode;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestCatalogTest {

    private final QuestCatalog catalog = new QuestCatalog();

    @Test
    void everyNodeIsReachableFromTheStart() {
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(QuestCatalog.START_NODE);

        while (!queue.isEmpty()) {
            String id = queue.removeFirst();
            if (!visited.add(id)) {
                continue;
            }
            for (Choice choice : catalog.getNode(id).getChoices()) {
                queue.add(choice.getTargetNodeId());
            }
        }

        assertEquals(catalog.getNodes().keySet(), visited);
    }

    @Test
    void catalogHasFourVictoryEndingsAndTwoDefeatEndings() {
        int victories = 0;
        int defeats = 0;
        for (QuestNode node : catalog.getNodes().values()) {
            if (node.isEnding() && node.getEndingType() == EndingType.VICTORY) {
                victories++;
            }
            if (node.isEnding() && node.getEndingType() == EndingType.DEFEAT) {
                defeats++;
            }
        }

        assertEquals(4, victories);
        assertEquals(2, defeats);
    }

    @Test
    void hiddenGateChoicesAppearOnlyAfterTheirFlagsAreEarned() {
        GameState state = new GameState("Тест", "gate", 0);

        assertEquals(2, catalog.getAvailableChoices(state).size());
        assertFalse(hasChoice(state, "use_shard"));

        state.addFlag(QuestCatalog.SHARD);
        state.addFlag(QuestCatalog.TRUTH);
        state.addFlag(QuestCatalog.SEAL_SPELL);
        state.addFlag(QuestCatalog.ECHO_TRUST);

        assertEquals(6, catalog.getAvailableChoices(state).size());
        assertTrue(hasChoice(state, "use_shard"));
        assertTrue(hasChoice(state, "speak_truth"));
        assertTrue(hasChoice(state, "cast_seal"));
        assertTrue(hasChoice(state, "free_echo"));
    }

    private boolean hasChoice(GameState state, String choiceId) {
        for (Choice choice : catalog.getAvailableChoices(state)) {
            if (choice.getId().equals(choiceId)) {
                return true;
            }
        }
        return false;
    }
}
