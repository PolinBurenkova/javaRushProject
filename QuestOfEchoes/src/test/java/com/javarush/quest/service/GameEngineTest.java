package com.javarush.quest.service;

import com.javarush.quest.model.EndingType;
import com.javarush.quest.model.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameEngine engine;
    private GameState game;

    @BeforeEach
    void setUp() {
        engine = new GameEngine(new QuestCatalog());
        game = engine.startGame("Арина", 0);
    }

    @Test
    void newGameStartsInTheAwakeningRoom() {
        assertEquals("awakening", game.getCurrentNodeId());
        assertEquals("Арина", game.getPlayerName());
        assertEquals(0, game.getMoves());
        assertEquals(0, game.getGamesCompleted());
        assertFalse(game.isFinished());
        assertEquals(1, game.getHistory().size());
        assertEquals("Пробуждение", game.getHistory().get(0));
    }

    @Test
    void shardPathEndsInVictory() {
        engine.choose(game, "inspect_mirror");
        engine.choose(game, "take_shard");
        engine.choose(game, "go_gate");
        engine.choose(game, "use_shard");

        assertTrue(game.hasFlag(QuestCatalog.SHARD));
        assertEquals("ending_escape", game.getCurrentNodeId());
        assertEquals(EndingType.VICTORY, game.getEndingType());
        assertEquals(1, game.getGamesCompleted());
        assertEquals(4, game.getMoves());
        assertTrue(game.isFinished());
    }

    @Test
    void truthPathEndsInVictory() {
        engine.choose(game, "listen_voice");
        engine.choose(game, "ask_voice");
        engine.choose(game, "accept_truth");
        engine.choose(game, "go_gate");
        engine.choose(game, "speak_truth");

        assertEquals("ending_truth", game.getCurrentNodeId());
        assertEquals(EndingType.VICTORY, game.getEndingType());
    }

    @Test
    void librarySealPathEndsInVictory() {
        engine.choose(game, "open_door");
        engine.choose(game, "go_library");
        engine.choose(game, "read_journal");
        engine.choose(game, "memorize_seal");
        engine.choose(game, "go_gate");
        engine.choose(game, "cast_seal");

        assertEquals("ending_seal", game.getCurrentNodeId());
        assertEquals(EndingType.VICTORY, game.getEndingType());
        assertTrue(game.hasFlag(QuestCatalog.SEAL_SPELL));
    }

    @Test
    void trustingTheEchoUnlocksItsOwnEnding() {
        engine.choose(game, "listen_voice");
        engine.choose(game, "trust_voice");
        engine.choose(game, "go_gate");
        engine.choose(game, "free_echo");

        assertEquals("ending_freedom", game.getCurrentNodeId());
        assertEquals(EndingType.VICTORY, game.getEndingType());
        assertTrue(game.hasFlag(QuestCatalog.ECHO_TRUST));
    }

    @Test
    void forcingTheGateIsDefeatAndCountsTheGame() {
        engine.choose(game, "open_door");
        engine.choose(game, "go_gate");
        engine.choose(game, "force_gate");

        assertEquals("ending_echo", game.getCurrentNodeId());
        assertEquals(EndingType.DEFEAT, game.getEndingType());
        assertEquals(1, game.getGamesCompleted());
        assertEquals(3, game.getMoves());
    }

    @Test
    void collapsingTowerPathIsDefeat() {
        engine.choose(game, "open_door");
        engine.choose(game, "go_clocktower");
        engine.choose(game, "break_clock");
        engine.choose(game, "hide_in_walls");

        assertEquals("ending_buried", game.getCurrentNodeId());
        assertEquals(EndingType.DEFEAT, game.getEndingType());
    }

    @Test
    void aHiddenChoiceCannotBeSubmittedWithoutItsFlag() {
        engine.choose(game, "open_door");
        engine.choose(game, "go_gate");

        InvalidChoiceException exception = assertThrows(
                InvalidChoiceException.class,
                () -> engine.choose(game, "use_shard"));

        assertTrue(exception.getMessage().contains("not available"));
        assertEquals("gate", game.getCurrentNodeId());
        assertEquals(2, game.getMoves());
        assertFalse(game.hasFlag(QuestCatalog.SHARD));
    }

    @Test
    void unknownChoiceIsRejectedWithoutChangingTheState() {
        InvalidChoiceException exception = assertThrows(
                InvalidChoiceException.class,
                () -> engine.choose(game, "fly_to_the_moon"));

        assertTrue(exception.getMessage().contains("Unknown choice"));
        assertEquals("awakening", game.getCurrentNodeId());
        assertEquals(0, game.getMoves());
    }

    @Test
    void aFinishedGameRejectsFurtherChoices() {
        engine.choose(game, "open_door");
        engine.choose(game, "go_gate");
        engine.choose(game, "force_gate");

        assertThrows(InvalidChoiceException.class, () -> engine.choose(game, "return_from_gate"));
        assertEquals("ending_echo", game.getCurrentNodeId());
    }

    @Test
    void startGameKeepsCompletedGamesAndRejectsBlankName() {
        GameState next = engine.startGame("Борис", 3);

        assertEquals(3, next.getGamesCompleted());
        assertThrows(IllegalArgumentException.class, () -> engine.startGame("   ", 0));
        assertThrows(IllegalArgumentException.class, () -> engine.startGame("Борис", -1));
    }

    @Test
    void wrongRiddleAnswerReturnsToTheMirrorAndCanBeRetried() {
        engine.choose(game, "inspect_mirror");
        engine.choose(game, "ask_mirror");
        engine.choose(game, "answer_name");

        assertEquals("mirror", game.getCurrentNodeId());
        engine.choose(game, "ask_mirror");
        engine.choose(game, "answer_silence");
        assertEquals("hallway", game.getCurrentNodeId());
    }
}
