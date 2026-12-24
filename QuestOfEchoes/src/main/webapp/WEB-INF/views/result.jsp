<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title><c:out value="${node.title}"/> — Эхо Забвения</title>
</head>
<body>
<div class="backdrop" aria-hidden="true"></div>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <c:set var="endingClass" value="${victory ? 'ending--victory' : 'ending--defeat'}"/>
    <main class="shell result">
        <section class="ending ${endingClass}">
            <div class="ending__glow" aria-hidden="true"></div>
            <p class="eyebrow">Финал странствия</p>
            <p class="ending__label">
                <c:choose>
                    <c:when test="${victory}">Победа</c:when>
                    <c:otherwise>Поражение</c:otherwise>
                </c:choose>
            </p>
            <h1><c:out value="${node.title}"/></h1>
            <p class="ending__text"><c:out value="${node.text}"/></p>

            <dl class="stats stats--wide">
                <div>
                    <dt>Странник</dt>
                    <dd><c:out value="${game.playerName}"/></dd>
                </div>
                <div>
                    <dt>Шагов в партии</dt>
                    <dd>${game.moves}</dd>
                </div>
                <div>
                    <dt>Завершено партий</dt>
                    <dd>${game.gamesCompleted}</dd>
                </div>
            </dl>

            <div class="ending__actions">
                <c:url var="restartUrl" value="/restart"/>
                <form method="post" action="${restartUrl}">
                    <button class="button" type="submit">Пройти ещё раз</button>
                </form>
                <c:url var="welcomeUrl" value="/welcome"/>
                <a class="button button--ghost" href="${welcomeUrl}">Сменить имя</a>
            </div>
        </section>

        <aside class="side-panel">
            <div class="side-card">
                <p class="eyebrow eyebrow--small">Хроника пути</p>
                <ol class="timeline">
                    <c:forEach items="${game.history}" var="step" varStatus="status">
                        <li class="timeline__item${status.last ? ' timeline__item--last' : ''}">
                            <span class="timeline__dot" aria-hidden="true"></span>
                            <span><c:out value="${step}"/></span>
                        </li>
                    </c:forEach>
                </ol>
                <p class="side-card__note">
                    В новой партии имя и счётчик завершённых игр сохранятся —
                    их хранит сессия.
                </p>
            </div>
        </aside>
    </main>

    <%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</div>
</body>
</html>
