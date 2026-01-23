package com.quizsystem;

import java.util.ArrayList;
import java.util.List;

public class Quiz<T> implements IQuiz<T> {
    private String title;
    private List<IQuestion<T>> questions;

    public Quiz(String title) {
        this.title = title;
        this.questions = new ArrayList<>();
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void addQuestion(IQuestion<T> question) {
        questions.add(question);
    }

    @Override
    public List<IQuestion<T>> getQuestions() {
        return questions;
    }
}
