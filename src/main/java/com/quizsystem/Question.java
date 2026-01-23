package com.quizsystem;

import java.util.ArrayList;
import java.util.List;

public class Question<T> implements IQuestion<T> {
    private String text;
    private List<IAnswer<T>> answers;

    public Question(String text) {
        this.text = text;
        this.answers = new ArrayList<>();
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public void addAnswer(IAnswer<T> answer) {
        answers.add(answer);
    }

    @Override
    public List<IAnswer<T>> getAnswers() {
        return answers;
    }
}
