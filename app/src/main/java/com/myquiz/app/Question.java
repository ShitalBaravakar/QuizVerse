package com.myquiz.app;

public class Question {
    public final String text;
    public final String[] options;
    public final int correct; // index 0-3
    public final String hint;
    public final String explanation;
    public final String topic;

    public Question(String text, String[] options, int correct, String hint, String explanation, String topic) {
        this.text = text;
        this.options = options;
        this.correct = correct;
        this.hint = hint;
        this.explanation = explanation;
        this.topic = topic;
    }
}
