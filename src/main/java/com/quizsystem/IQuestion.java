package com.quizsystem;

import java.util.List;

public interface IQuestion<T> {
    String getText();

    void addAnswer(IAnswer<T> answer);

    List<IAnswer<T>> getAnswers();
}
