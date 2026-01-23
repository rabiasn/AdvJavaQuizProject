package com.quizsystem;

public class Answer<T> implements IAnswer<T> {
    private T text;
    private boolean isCorrect;

    public Answer(T text, boolean isCorrect) {
        this.text = text;
        this.isCorrect = isCorrect;
    }

    @Override
    public T getText() {
        return text;
    }

    @Override
    public boolean isCorrect() {
        return isCorrect;
    }
}
