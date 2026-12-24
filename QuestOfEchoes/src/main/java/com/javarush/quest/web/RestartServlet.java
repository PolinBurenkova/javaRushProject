package com.javarush.quest.web;

import com.javarush.quest.model.GameState;
import com.javarush.quest.service.GameServices;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/restart")
public class RestartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final org.apache.logging.log4j.Logger LOG =
            org.apache.logging.log4j.LogManager.getLogger(RestartServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || GameServices.SESSION.getGame(session) == null) {
            redirect(request, response, "/welcome");
            return;
        }
        try {
            GameState game = GameServices.SESSION.restart(session);
            LOG.info("New run for '{}', completed games: {}", game.getPlayerName(), game.getGamesCompleted());
            redirect(request, response, "/game");
        } catch (IllegalStateException exception) {
            LOG.warn("Cannot restart without a game: {}", exception.getMessage());
            redirect(request, response, "/welcome");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        redirect(request, response, "/welcome");
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }
}
