<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Эхо Забвения — текстовый квест</title>
</head>
<body>
<div class="backdrop" aria-hidden="true"></div>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main class="shell welcome">
        <section class="intro">
            <p class="eyebrow">Модуль 3 · Java Professional</p>
            <h1>Башня помнит<br>твоё имя</h1>
            <p class="lead">
                Ты просыпаешься в круглом зале, где время остановилось на полуночи.
                Зеркало показывает чужое лицо, а шёпот под потолком знает то, чего не помнишь ты.
            </p>
            <p class="intro__text">
                На каждом шаге выбор меняет следующий вопрос. Собери ключи — осколок,
                правду, формулу печати или доверие Эху — и реши, чем заплатить за выход.
            </p>
            <div class="intro__facts" aria-label="Кратко об игре">
                <span>ветвящийся сюжет</span>
                <span>4 победы · 2 поражения</span>
                <span>прогресс в сессии</span>
            </div>
        </section>

        <section class="panel entry-panel" aria-labelledby="entry-title">
            <div class="ornament" aria-hidden="true">✦</div>

            <c:if test="${not empty continuedGame}">
                <div class="continue-box">
                    <div>
                        <p class="eyebrow eyebrow--small">Незаконченное странствие</p>
                        <p class="continue-box__name"><c:out value="${continuedGame.playerName}"/></p>
                        <p class="continue-box__meta">
                            <c:choose>
                                <c:when test="${continuedGame.finished}">
                                    Итог последней игры уже ждёт.
                                </c:when>
                                <c:otherwise>
                                    Ты остановился на шаге ${continuedGame.moves + 1}.
                                </c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                    <c:url var="continueUrl" value="${continuedGame.finished ? '/result' : '/game'}"/>
                    <a class="button button--ghost button--compact" href="${continueUrl}">
                        <c:choose>
                            <c:when test="${continuedGame.finished}">Смотреть итог</c:when>
                            <c:otherwise>Продолжить</c:otherwise>
                        </c:choose>
                    </a>
                </div>
            </c:if>

            <h2 id="entry-title">Новое странствие</h2>
            <p class="panel__hint">Назови себя — башня должна знать, кого искать.</p>

            <c:url var="startUrl" value="/start"/>
            <form class="entry-form" method="post" action="${startUrl}">
                <label for="playerName">Имя странника</label>
                <div class="input-row">
                    <input id="playerName"
                           name="playerName"
                           type="text"
                           maxlength="30"
                           minlength="2"
                           autocomplete="nickname"
                           placeholder="Например, Арина"
                           value="<c:out value='${playerName}'/>"
                           required
                           autofocus>
                    <button class="button" type="submit">Войти в башню</button>
                </div>
                <c:if test="${not empty error}">
                    <p class="form-error" role="alert"><c:out value="${error}"/></p>
                </c:if>
            </form>

            <p class="fine-print">
                Имя и число завершённых партий хранятся в HTTP-сессии.
                Закроешь вкладку — башня не забудет тебя 30 минут.
            </p>
        </section>
    </main>

    <section class="shell codex" aria-labelledby="codex-title">
        <div class="section-heading">
            <p class="eyebrow">Как играть</p>
            <h2 id="codex-title">Три правила выживания</h2>
        </div>
        <div class="codex__grid">
            <article class="codex__card">
                <span class="codex__number">01</span>
                <h3>Слушай внимательно</h3>
                <p>Ответ меняет не только следующий зал, но и то, какие врата откроются в финале.</p>
            </article>
            <article class="codex__card">
                <span class="codex__number">02</span>
                <h3>Ищи предметы</h3>
                <p>Осколок зеркала, дневник смотрителя и формула печати — разные способы выйти наружу.</p>
            </article>
            <article class="codex__card">
                <span class="codex__number">03</span>
                <h3>Решай, что важнее</h3>
                <p>У победы может быть цена, а у поражения — неожиданное продолжение.</p>
            </article>
        </div>
    </section>

    <%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</div>
</body>
</html>
