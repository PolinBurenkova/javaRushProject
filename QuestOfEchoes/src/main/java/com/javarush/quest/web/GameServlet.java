package com.javarush.quest.web;

import com.javarush.quest.model.GameState;
import com.javarush.quest.model.QuestNode;
import com.javarush.quest.service.GameServices;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/game")
public class GameServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            redirect(request, response, "/welcome");
            return;
        }
        GameState game = GameServices.SESSION.getGame(session);
        if (game == null) {
            redirect(request, response, "/welcome");
            return;
        }
        if (game.isFinished()) {
            redirect(request, response, "/result");
            return;
        }

        QuestNode node = GameServices.ENGINE.getCurrentNode(game);
        request.setAttribute("game", game);
        request.setAttribute("node", node);
        request.setAttribute("choices", GameServices.ENGINE.getAvailableChoices(game));
        request.setAttribute("recentHistory", lastItems(game.getHistory(), 6));
        request.getRequestDispatcher("/WEB-INF/views/game.jsp").forward(request, response);
    }

    private List<String> lastItems(List<String> source, int count) {
        int from = Math.max(0, source.size() - count);
        return new ArrayList<>(source.subList(from, source.size()));
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }
}
