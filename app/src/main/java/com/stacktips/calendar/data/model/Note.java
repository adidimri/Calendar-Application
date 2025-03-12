package com.stacktips.calendar.data.model;

public class Note {
    private String name;
    private int score;

    public Note() {
        this.name = "מטלה";
        this.score = 0;
    }

    public Note(String name, int score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
