package com.javarush.quest.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A single scene of the text quest.
 */
public final class QuestNode implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final String text;
    private final List<Choice> choices;
    private final EndingType endingType;

    public QuestNode(String id, String title, String text, List<Choice> choices, EndingType endingType) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.text = Objects.requireNonNull(text, "text");
        this.choices = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(choices, "choices")));
        this.endingType = Objects.requireNonNull(endingType, "endingType");
    }

    public static QuestNode story(String id, String title, String text, List<Choice> choices) {
        return new QuestNode(id, title, text, choices, EndingType.NONE);
    }

    public static QuestNode ending(String id, String title, String text, EndingType endingType) {
        return new QuestNode(id, title, text, Collections.<Choice>emptyList(), endingType);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public EndingType getEndingType() {
        return endingType;
    }

    public boolean isEnding() {
        return endingType.isCompleted();
    }
}
