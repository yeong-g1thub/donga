
package com.springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "races")
public class Race {

    // 레이스 등급
    public enum Grade {
        GI,
        GII,
        GIII
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    @Column(name = "year_group")
    private Integer yearGroup;

    private Integer month;

    private Integer turn;

    private String ground;

    private Integer distance;

    @Column(name = "victory_group_key")
    private String victoryGroupKey;

    // 기본 생성자
    protected Race() {
    }

    // Getter
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Grade getGrade() {
        return grade;
    }

    public Integer getYearGroup() {
        return yearGroup;
    }

    public Integer getMonth() {
        return month;
    }

    public Integer getTurn() {
        return turn;
    }

    public String getGround() {
        return ground;
    }

    public Integer getDistance() {
        return distance;
    }

    public String getVictoryGroupKey() {
        return victoryGroupKey;
    }

    // Setter
    public void setName(String name) {
        this.name = name;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    public void setYearGroup(Integer yearGroup) {
        this.yearGroup = yearGroup;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public void setTurn(Integer turn) {
        this.turn = turn;
    }

    public void setGround(String ground) {
        this.ground = ground;
    }

    public void setDistance(Integer distance) {
        this.distance = distance;
    }

    public void setVictoryGroupKey(String victoryGroupKey) {
        this.victoryGroupKey = victoryGroupKey;
    }
}
