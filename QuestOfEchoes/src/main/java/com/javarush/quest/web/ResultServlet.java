package com.javarush.quest.web;

import com.javarush.quest.model.EndingType;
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

@WebServlet("/result")
public class ResultServlet extends HttpServlet {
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
        if (!game.isFinished()) {
            redirect(request, response, "/game");
            return;
        }

        QuestNode ending = GameServices.ENGINE.getCurrentNode(game);
        request.setAttribute("game", game);
        request.setAttribute("node", ending);
        request.setAttribute("endingType", game.getEndingType());
        request.setAttribute("victory", game.getEndingType() == EndingType.VICTORY);
        request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request, response);
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }
}
