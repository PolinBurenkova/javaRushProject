package com.javarush.quest.service;

import com.javarush.quest.model.Choice;
import com.javarush.quest.model.EndingType;
import com.javarush.quest.model.GameState;
import com.javarush.quest.model.QuestNode;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable description of the "Echo of Oblivion" text quest.
 */
public final class QuestCatalog {

    public static final String START_NODE = "awakening";
    public static final String SHARD = "shard";
    public static final String TRUTH = "truth";
    public static final String SEAL_SPELL = "seal_spell";
    public static final String ECHO_TRUST = "echo_trust";

    private final Map<String, QuestNode> nodes;

    public QuestCatalog() {
        Map<String, QuestNode> graph = new LinkedHashMap<>();

        graph.put("awakening", QuestNode.story(
                "awakening",
                "Пробуждение",
                "Ты приходишь в себя на холодном полу круглого зала. Свечи давно погасли, но стены "
                        + "светятся тусклым светом. В центре стоит треснувшее зеркало, за ним — дверь без ручки. "
                        + "С потолка доносится шёпот, похожий на твой собственный голос.",
                Arrays.asList(
                        new Choice("inspect_mirror", "Осмотреть зеркало", "mirror"),
                        new Choice("open_door", "Открыть дверь", "hallway"),
                        new Choice("listen_voice", "Прислушаться к шёпоту", "voice")
                )));

        graph.put("mirror", QuestNode.story(
                "mirror",
                "Зеркало",
                "В отражении — не ты. Двойник улыбается и стучит пальцем по стеклу. У ног лежит чёрный "
                        + "осколок, острый, как лезвие. Зеркало словно ждёт, что ты скажешь.",
                Arrays.asList(
                        new Choice("take_shard", "Забрать осколок", "hallway", null, SHARD),
                        new Choice("ask_mirror", "Спросить, кто это", "riddle"),
                        new Choice("leave_mirror", "Отвернуться от зеркала", "hallway")
                )));

        graph.put("riddle", QuestNode.story(
                "riddle",
                "Загадка отражения",
                "Двойник шепчет: «Я исчезаю, как только меня произносят. Кто я?» Его улыбка становится шире.",
                Arrays.asList(
                        new Choice("answer_silence", "Тишина", "hallway"),
                        new Choice("answer_name", "Имя", "mirror"),
                        new Choice("refuse_riddle", "Не отвечать", "hallway")
                )));

        graph.put("voice", QuestNode.story(
                "voice",
                "Шёпот",
                "Голос называет тебя по имени, которого ты не помнишь. Он просит выпустить его из башни и "
                        + "обещает вернуть память. В его словах есть и правда, и холод.",
                Arrays.asList(
                        new Choice("trust_voice", "Поверить голосу", "hallway", null, ECHO_TRUST),
                        new Choice("ask_voice", "Спросить, кто он", "entity_name"),
                        new Choice("ignore_voice", "Не слушать голос", "hallway")
                )));

        graph.put("entity_name", QuestNode.story(
                "entity_name",
                "Имя из трещины",
                "Голос произносит имя — твоё. Это ты, запертый по ту сторону времени. Эхо говорит, что врата "
                        + "открываются правдой, и просит не отрекаться от неё.",
                Arrays.asList(
                        new Choice("accept_truth", "Принять правду", "hallway", null, TRUTH),
                        new Choice("deny_truth", "Отвергнуть правду", "hallway")
                )));

        graph.put("hallway", QuestNode.story(
                "hallway",
                "Коридор трёх дверей",
                "Из зала ведёт длинный коридор. Слева — библиотека, справа — часовая башня, впереди — врата "
                        + "с рунами. Над ними горит надпись: «Слово, ключ и время».",
                Arrays.asList(
                        new Choice("go_library", "Войти в библиотеку", "library"),
                        new Choice("go_clocktower", "Подняться на часовую башню", "clocktower"),
                        new Choice("go_gate", "Подойти к рунным вратам", "gate"),
                        new Choice("return_hall", "Вернуться в круглый зал", "awakening")
                )));

        graph.put("library", QuestNode.story(
                "library",
                "Библиотека",
                "Стеллажи уходят под самый потолок. На столе лежит дневник смотрителя башни, а рядом — "
                        + "сломанная чернильница. В воздухе пахнет старой бумагой и пылью.",
                Arrays.asList(
                        new Choice("read_journal", "Прочитать дневник", "library_insight"),
                        new Choice("leave_library", "Вернуться в коридор", "hallway")
                )));

        graph.put("library_insight", QuestNode.story(
                "library_insight",
                "Тайна смотрителя",
                "Записи рассказывают: башня — тюрьма для Эха, части самого странника. Запереть его можно "
                        + "только формулой печати, а открыть врата — осколком зеркала или настоящим именем. "
                        + "На последней странице дрожащей рукой выведено заклинание.",
                Arrays.asList(
                        new Choice("memorize_seal", "Запомнить формулу печати", "hallway", null, SEAL_SPELL),
                        new Choice("close_journal", "Закрыть дневник", "hallway")
                )));

        graph.put("clocktower", QuestNode.story(
                "clocktower",
                "Часовая башня",
                "Огромные часы стоят на полуночи. Внутри механизма тлеет тусклый огонёк, а стрелки словно "
                        + "ждут прикосновения. Где-то глубоко в стенах гудит механизм.",
                Arrays.asList(
                        new Choice("wind_clock", "Завести часы", "clock_awake"),
                        new Choice("break_clock", "Остановить механизм", "clock_broken"),
                        new Choice("leave_tower", "Спуститься обратно", "hallway")
                )));

        graph.put("clock_awake", QuestNode.story(
                "clock_awake",
                "Время сдвинулось",
                "Стрелки трогаются с места. По башне проходит дрожь, шёпот становится громче, а врата в конце "
                        + "коридора наливаются светом. У тебя появилось время — но его не так много.",
                Arrays.asList(
                        new Choice("hurry_to_gate", "Спешить к вратам", "gate"),
                        new Choice("return_from_clock", "Вернуться в коридор", "hallway")
                )));

        graph.put("clock_broken", QuestNode.story(
                "clock_broken",
                "Полночь",
                "Механизм с треском замирает. Башня вздрагивает, с потолка сыплется камень. Выход из коридора "
                        + "ещё виден, но стены начинают оседать.",
                Arrays.asList(
                        new Choice("run_to_gate", "Бежать к вратам", "gate"),
                        new Choice("hide_in_walls", "Спрятаться в нише", "ending_buried"),
                        new Choice("run_to_hall", "Бежать в круглый зал", "hallway")
                )));

        graph.put("gate", QuestNode.story(
                "gate",
                "Рунные врата",
                "Перед тобой врата с четырьмя пустыми пазами. По ту сторону — рассвет, которого ты не помнишь. "
                        + "Эхо шепчет: «Выбери, чем заплатишь». В глубине башни что-то тяжело вздыхает.",
                Arrays.asList(
                        new Choice("use_shard", "Вставить осколок зеркала", "ending_escape", SHARD, null),
                        new Choice("speak_truth", "Произнести настоящее имя", "ending_truth", TRUTH, null),
                        new Choice("cast_seal", "Прочитать формулу печати", "ending_seal", SEAL_SPELL, null),
                        new Choice("free_echo", "Открыть врата вместе с Эхом", "ending_freedom", ECHO_TRUST, null),
                        new Choice("force_gate", "Ударить по вратам", "ending_echo"),
                        new Choice("return_from_gate", "Отступить в коридор", "hallway")
                )));

        graph.put("ending_escape", QuestNode.ending(
                "ending_escape",
                "Рассвет",
                "Осколок входит в паз. Врата открываются, и ты делаешь шаг в рассвет. Башня остаётся позади, "
                        + "но отражение в стекле улыбается тебе вслед. Ты свободен — хотя бы сегодня.",
                EndingType.VICTORY));

        graph.put("ending_truth", QuestNode.ending(
                "ending_truth",
                "Истинное имя",
                "Ты произносишь имя. Эхо замирает, стены перестают шептать, а память возвращается вспышками. "
                        + "Ты выбираешься из башни тем, кем был всегда. Правда оказалась ключом.",
                EndingType.VICTORY));

        graph.put("ending_seal", QuestNode.ending(
                "ending_seal",
                "Печать",
                "Заклинание ложится на врата. Эхо затихает, башня засыпает, и рассвет встречает тебя у подножия. "
                        + "Ты уходишь, но память о себе остаётся за печатью.",
                EndingType.VICTORY));

        graph.put("ending_freedom", QuestNode.ending(
                "ending_freedom",
                "Двое",
                "Ты называешь Эхо частью себя, и врата открываются для вас двоих. На рассвете ты впервые слышишь "
                        + "не шёпот, а собственный смех. Где-то в глубине башни просыпается новая дверь.",
                EndingType.VICTORY));

        graph.put("ending_echo", QuestNode.ending(
                "ending_echo",
                "Новое Эхо",
                "Ты бьёшь по вратам силой. Они не поддаются, а твой голос растворяется в шёпоте. Теперь в башне "
                        + "на одно эхо больше.",
                EndingType.DEFEAT));

        graph.put("ending_buried", QuestNode.ending(
                "ending_buried",
                "Под обломками",
                "Башня рушится. Ты остаёшься во тьме, и последнее, что ты слышишь, — собственное имя, "
                        + "произнесённое чужим голосом.",
                EndingType.DEFEAT));

        validate(graph);
        this.nodes = Collections.unmodifiableMap(graph);
    }

    private void validate(Map<String, QuestNode> graph) {
        if (!graph.containsKey(START_NODE)) {
            throw new IllegalStateException("Start node is missing: " + START_NODE);
        }
        for (QuestNode node : graph.values()) {
            if (node.isEnding() && !node.getChoices().isEmpty()) {
                throw new IllegalStateException("Ending node must not have choices: " + node.getId());
            }
            if (!node.isEnding() && node.getChoices().isEmpty()) {
                throw new IllegalStateException("Story node must have at least one choice: " + node.getId());
            }
            for (Choice choice : node.getChoices()) {
                if (!graph.containsKey(choice.getTargetNodeId())) {
                    throw new IllegalStateException("Unknown target node '" + choice.getTargetNodeId()
                            + "' from choice '" + choice.getId() + "'");
                }
            }
        }
    }

    public QuestNode getNode(String id) {
        QuestNode node = nodes.get(id);
        if (node == null) {
            throw new IllegalArgumentException("Unknown quest node: " + id);
        }
        return node;
    }

    public QuestNode getNode(GameState state) {
        return getNode(state.getCurrentNodeId());
    }

    public Map<String, QuestNode> getNodes() {
        return nodes;
    }

    public List<Choice> getAvailableChoices(GameState state) {
        QuestNode node = getNode(state);
        List<Choice> available = new java.util.ArrayList<>();
        for (Choice choice : node.getChoices()) {
            if (choice.isAvailable(state.getFlags())) {
                available.add(choice);
            }
        }
        return available;
    }
}
