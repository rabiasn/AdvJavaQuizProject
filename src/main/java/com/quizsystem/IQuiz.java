package com.quizsystem;

import java.util.List;

public interface IQuiz<T> {
    void addQuestion(IQuestion<T> question);

    String getTitle();

    List<IQuestion<T>> getQuestions();
}

