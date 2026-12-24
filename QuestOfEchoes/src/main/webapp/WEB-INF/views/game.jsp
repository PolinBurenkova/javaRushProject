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

    <main class="shell game">
        <section class="progress-strip" aria-label="Пройденный путь">
            <span class="progress-strip__label">Твой путь</span>
            <ol class="trail">
                <c:forEach items="${recentHistory}" var="step" varStatus="status">
                    <li class="trail__step${status.last ? ' trail__step--current' : ''}">
                        <c:out value="${step}"/>
                    </li>
                </c:forEach>
            </ol>
            <span class="progress-strip__moves">шагов: ${game.moves}</span>
        </section>

        <div class="game-layout">
            <article class="scene">
                <p class="eyebrow">Шаг ${game.moves + 1}</p>
                <h1><c:out value="${node.title}"/></h1>
                <p class="scene__text"><c:out value="${node.text}"/></p>

                <c:url var="choiceUrl" value="/choice"/>
                <form class="choices" method="post" action="${choiceUrl}">
                    <p class="choices__hint">Что ты сделаешь?</p>
                    <c:forEach items="${choices}" var="choice" varStatus="status">
                        <button class="choice" type="submit" name="choiceId" value="${choice.id}">
                            <span class="choice__number">${status.index + 1}</span>
                            <span class="choice__label"><c:out value="${choice.label}"/></span>
                            <span class="choice__arrow" aria-hidden="true">→</span>
                        </button>
                    </c:forEach>
                </form>
            </article>

            <aside class="side-panel" aria-label="Состояние партии">
                <div class="side-card">
                    <p class="eyebrow eyebrow--small">Странник</p>
                    <p class="side-card__name"><c:out value="${game.playerName}"/></p>
                    <dl class="stats">
                        <div>
                            <dt>Завершено партий</dt>
                            <dd>${game.gamesCompleted}</dd>
                        </div>
                        <div>
                            <dt>Текущий шаг</dt>
                            <dd>${game.moves + 1}</dd>
                        </div>
                        <div>
                            <dt>Найдено ключей</dt>
                            <dd>${game.flagCount}</dd>
                        </div>
                    </dl>
                    <p class="side-card__note">
                        Некоторые ответы появляются только после того, как ты нашёл нужный ключ.
                    </p>
                </div>

                <c:url var="restartUrl" value="/restart"/>
                <form class="restart-form" method="post" action="${restartUrl}"
                      onsubmit="return confirm('Начать партию заново? Прогресс текущего пути будет потерян.');">
                    <button class="button button--ghost button--full" type="submit">Начать заново</button>
                </form>
            </aside>
        </div>
    </main>

    <%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</div>
</body>
</html>
