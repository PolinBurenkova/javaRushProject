# Эхо Забвения

Финальный проект модуля **3. Java Professional** на JavaRush: текстовый квест с ветвящимся сюжетом, сессией игрока и шестью финалами.

Проект сделан по требованиям финального задания: **Maven + Servlet + JSP + JSTL + Tomcat 9 + JUnit**, с приветственной страницей, рестартом после победы/поражения и хранением состояния в `HttpSession`.

![Приветственная страница](docs/welcome.png)

## Стек

| Слой | Технологии |
|---|---|
| Сборка | Maven, WAR |
| Сервер | Apache Tomcat 9 (проверено на 9.0.125) |
| Java | JDK 8+ (`javax.servlet`, Servlet 4.0) |
| Веб | Servlet API, JSP, JSTL 1.2 |
| Логирование | Log4j 2 |
| Тесты | JUnit 5, Mockito 4 |
| Фронтенд | JSP/JSTL, HTML, CSS без внешних зависимостей |

> Важно: Tomcat 9 использует пространство имён `javax.*`. Проект сознательно не использует `jakarta.*` и не предназначен для Tomcat 10/11 без миграции.

## Что умеет игра

- Ветвящийся сюжет из **18 сцен** и **6 финалов** (4 победы, 2 поражения).
- Вопросы зависят от предыдущих ответов; четыре финальных выбора открываются только при наличии нужного флага:
  - осколок зеркала;
  - правда о себе;
  - формула печати из дневника;
  - доверие Эху.
- Имя игрока, текущая сцена, история пути, найденные флаги и число завершённых партий хранятся в сессии.
- После победы или поражения можно начать заново: имя и счётчик завершённых партий сохраняются.
- «Начать заново» доступно и во время текущей партии.
- Приветственная страница с предысторией и правилами.
- Логирование старта, выборов, финала, рестарта и некорректных запросов через Log4j 2.
- Защита от подмены выбора: сервер принимает только существующий и доступный вариант, а не произвольный `targetNodeId`.

### Маршруты

| Метод | URL | Назначение |
|---|---|---|
| GET | `/` → `/welcome` | приветствие, форма имени, продолжение партии |
| POST | `/start` | начать новую партию |
| GET | `/game` | текущая сцена и доступные ответы |
| POST | `/choice` | применить выбор |
| GET | `/result` | финал и статистика |
| POST | `/restart` | начать партию заново |

## Архитектура

```
Browser (HTML/CSS)
      │  HTTP + JSESSIONID
      ▼
EncodingFilter (UTF-8)
      ▼
Controllers — Servlet
  WelcomeServlet  StartServlet  GameServlet
  ChoiceServlet   ResultServlet RestartServlet
      │
      │  GameSessionService хранит GameState в HttpSession
      ▼
GameEngine ──► QuestCatalog (граф сцен и выборов)
      │
      ▼
JSP + JSTL  ◄── GameState / QuestNode / Choice
```

Использованы принципы MVC и разделение ответственности:

- `model` — `GameState`, `QuestNode`, `Choice`, `EndingType`;
- `service` — `GameEngine`, `QuestCatalog`, `GameSessionService`, `NameValidator`;
- `web` — сервлеты-контроллеры и `EncodingFilter`;
- `WEB-INF/views` — JSP-представления, недоступные напрямую из браузера.

`GameEngine` не хранит состояние: одно и то же состояние можно безопасно обрабатывать для разных сессий. Вся изменяемая информация лежит в `GameState`, который реализует `Serializable` и находится в `HttpSession`.

### Жизненный цикл одного хода

1. `POST /choice` с `choiceId`.
2. `GameSessionService` достаёт `GameState` из сессии.
3. `GameEngine` проверяет, что игра не завершена, выбор существует и доступен по флагам.
4. Применяются флаг, переход, счётчик шагов и история.
5. Если достигнут финал, увеличивается число завершённых партий.
6. Ответ перенаправляется по PRG: на `/game` или `/result`.

## Запуск

### Требования

- JDK 8 или новее;
- Maven 3.6+;
- Apache Tomcat 9.

### Тесты и сборка

```bash
mvn test
mvn clean package
```

Готовый WAR появится в `target/echo-quest.war`.

### Деплой в Tomcat 9

1. Скопируйте `target/echo-quest.war` в `TOMCAT_HOME/webapps/`.
2. Запустите Tomcat (`bin/startup.bat` или `bin/startup.sh`).
3. Откройте `http://localhost:8080/echo-quest/`.

Если нужен корневой путь `/`, переименуйте WAR в `ROOT.war` и удалите старую папку `webapps/ROOT`.

### Запуск из IntelliJ IDEA

1. Import/Open проект `QuestOfEchoes` как Maven-проект.
2. `Run → Edit Configurations → + → Tomcat Server → Local`.
3. Укажите `Application server` — распакованный Tomcat 9.
4. Во вкладке `Deployment` добавьте artifact `echo-quest:war exploded`.
5. `Application context` оставьте `/echo-quest` (или `/`).
6. Запустите конфигурацию.

## Тесты

```text
GameEngineTest          12 тестов — все ветки, финалы, скрытые выборы, ошибки, счётчики
GameSessionServiceTest   6 тестов — сессия, рестарт, сохранение имени и статистики
NameValidatorTest        9 тестов — кириллица, пробелы, длина, недопустимые символы
QuestCatalogTest         3 теста — достижимость всех сцен, финалы, условные выборы
────────────────────────────────────────────────────────────────────────────
Итого                   30 тестов
```

Запуск:

```bash
mvn test
```

Тесты покрывают именно бизнес-логику квеста. Сценарии сервлетов дополнительно проверены вручную и через HTTP-запросы на Tomcat 9.

## Структура проекта

```text
QuestOfEchoes/
├── pom.xml
├── README.md
├── docs/
│   ├── welcome.png
│   ├── game.png
│   ├── result.png
│   └── java-professional-notes.md
└── src/
    ├── main/
    │   ├── java/com/javarush/quest/
    │   │   ├── model/
    │   │   ├── service/
    │   │   └── web/
    │   ├── resources/log4j2.xml
    │   └── webapp/
    │       ├── index.jsp
    │       ├── css/app.css
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/
    └── test/
```

## Скриншоты

| Сцена | Экран |
|---|---|
| Приветствие | ![Приветствие](docs/welcome.png) |
| Игровой экран | ![Игра](docs/game.png) |
| Финал | ![Финал](docs/result.png) |
| Мобильная версия | ![Мобильная версия](docs/result-mobile.png) |

## Соответствие требованиям JavaRush

- [x] Maven-проект.
- [x] Сервлеты, JSP, JSTL.
- [x] Tomcat 9.
- [x] Вопрос на каждом шаге зависит от предыдущего ответа.
- [x] После победы/поражения можно начать заново.
- [x] Информация хранится в сессии: имя, путь, флаги, число завершённых партий.
- [x] Логика покрыта JUnit-тестами.
- [x] Приветственная страница с предысторией.
- [x] Проект залит на GitHub: [PolinBurenkova/javaRushProject → QuestOfEchoes](https://github.com/PolinBurenkova/javaRushProject/tree/main/QuestOfEchoes).

## Конспект курса

Подробный краткий конспект по всем 20 уровням и 143 лекциям лежит в [`docs/java-professional-notes.md`](docs/java-professional-notes.md).
