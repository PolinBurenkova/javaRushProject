package com.javarush.quest.service;

import com.javarush.quest.model.EndingType;
import com.javarush.quest.model.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameSessionServiceTest {

    private GameSessionService service;
    private HttpSession session;
    private Map<String, Object> attributes;

    @BeforeEach
    void setUp() {
        service = new GameSessionService(new GameEngine(new QuestCatalog()));
        session = mock(HttpSession.class);
        attributes = new HashMap<>();
        when(session.getAttribute(anyString())).thenAnswer(invocation -> attributes.get(invocation.getArgument(0)));
        doAnswer(invocation -> {
            attributes.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
    }

    @Test
    void startNewGameStoresTheGameInTheSession() {
        GameState game = service.startNewGame(session, "  Арина  ");

        assertNotNull(game);
        assertEquals("Арина", game.getPlayerName());
        assertEquals("awakening", game.getCurrentNodeId());
        assertEquals(game, service.getGame(session));
    }

    @Test
    void aNewGameKeepsTheNumberOfFinishedRuns() {
        GameState first = service.startNewGame(session, "Арина");
        service.choose(session, "open_door");
        service.choose(session, "go_gate");
        service.choose(session, "force_gate");
        assertEquals(1, first.getGamesCompleted());

        GameState second = service.startNewGame(session, "Борис");

        assertEquals("Борис", second.getPlayerName());
        assertEquals(1, second.getGamesCompleted());
        assertEquals(0, second.getMoves());
        assertEquals(1, second.getHistory().size());
    }

    @Test
    void restartKeepsPlayerNameAndCompletedGames() {
        GameState first = service.startNewGame(session, "Арина");
        service.choose(session, "open_door");
        service.choose(session, "go_gate");
        service.choose(session, "force_gate");
        assertEquals(EndingType.DEFEAT, first.getEndingType());

        GameState restarted = service.restart(session);

        assertEquals("Арина", restarted.getPlayerName());
        assertEquals(1, restarted.getGamesCompleted());
        assertEquals("awakening", restarted.getCurrentNodeId());
        assertEquals(0, restarted.getMoves());
        assertTrue(restarted.getFlags().isEmpty());
        assertEquals(EndingType.NONE, restarted.getEndingType());
    }

    @Test
    void chooseUpdatesTheGameAndStoresTheResult() {
        service.startNewGame(session, "Арина");

        GameState game = service.choose(session, "inspect_mirror");

        assertEquals("mirror", game.getCurrentNodeId());
        assertEquals(game, service.getGame(session));
        assertEquals(1, game.getMoves());
    }

    @Test
    void chooseWithoutAGameFails() {
        assertNull(service.getGame(session));
        assertThrows(IllegalStateException.class, () -> service.choose(session, "open_door"));
    }

    @Test
    void restartWithoutAGameFails() {
        assertThrows(IllegalStateException.class, () -> service.restart(session));
    }
}
