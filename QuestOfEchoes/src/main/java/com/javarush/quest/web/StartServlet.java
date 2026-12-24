package com.javarush.quest.web;

import com.javarush.quest.model.GameState;
import com.javarush.quest.service.GameServices;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/start")
public class StartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final org.apache.logging.log4j.Logger LOG =
            org.apache.logging.log4j.LogManager.getLogger(StartServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rawName = request.getParameter("playerName");
        try {
            GameState game = GameServices.SESSION.startNewGame(request.getSession(), rawName);
            LOG.info("New game started by '{}', completed games: {}", game.getPlayerName(), game.getGamesCompleted());
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/game"));
        } catch (IllegalArgumentException exception) {
            LOG.debug("Rejected player name: {}", exception.getMessage());
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("playerName", rawName);
            request.getRequestDispatcher("/WEB-INF/views/welcome.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/welcome");
    }
}
