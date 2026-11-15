package com.springboot.domain;

public class RaceRecord {

    private String raceName;
    private RaceGrade grade;
    private boolean won;

    public RaceRecord(String raceName, RaceGrade grade) {
        this.raceName = raceName;
        this.grade = grade;
        this.won = false;
    }

    public String getRaceName() {
        return raceName;
    }

    public RaceGrade getGrade() {
        return grade;
    }

    public boolean isWon() {
        return won;
    }

    public void setWon(boolean won) {
        this.won = won;
    }
}
