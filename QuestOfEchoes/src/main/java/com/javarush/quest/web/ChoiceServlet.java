package com.javarush.quest.web;

import com.javarush.quest.model.GameState;
import com.javarush.quest.service.GameServices;
import com.javarush.quest.service.InvalidChoiceException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/choice")
public class ChoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final org.apache.logging.log4j.Logger LOG =
            org.apache.logging.log4j.LogManager.getLogger(ChoiceServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            redirect(request, response, "/welcome");
            return;
        }
        GameState current = GameServices.SESSION.getGame(session);
        if (current == null) {
            redirect(request, response, "/welcome");
            return;
        }

        String choiceId = request.getParameter("choiceId");
        try {
            GameState game = GameServices.SESSION.choose(session, choiceId);
            LOG.info("Player '{}' chose '{}', moves: {}, finished: {}",
                    game.getPlayerName(), choiceId, game.getMoves(), game.isFinished());
            if (game.isFinished()) {
                LOG.info("Game finished for '{}': {} in {} moves",
                        game.getPlayerName(), game.getEndingType(), game.getMoves());
                redirect(request, response, "/result");
            } else {
                redirect(request, response, "/game");
            }
        } catch (InvalidChoiceException exception) {
            // A stale page can submit a choice that is no longer available.
            LOG.warn("Invalid choice '{}' from player '{}': {}",
                    choiceId, current.getPlayerName(), exception.getMessage());
            redirect(request, response, current.isFinished() ? "/result" : "/game");
        } catch (IllegalStateException exception) {
            LOG.warn("Session lost its game: {}", exception.getMessage());
            redirect(request, response, "/welcome");
        }
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }
}
