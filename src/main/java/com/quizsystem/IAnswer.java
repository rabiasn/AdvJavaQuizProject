package com.quizsystem;

public interface IAnswer<T> {
    T getText();

    boolean isCorrect();
}
