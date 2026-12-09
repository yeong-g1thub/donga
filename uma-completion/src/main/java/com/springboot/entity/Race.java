package com.springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "races")

public class Race {

    public enum Grade {
        GI, GII, GIII
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Grade grade;
    
    @Column(name = "year_group", nullable = false)
    private Integer yearGroup;

    //개최 월
    private Integer month;

    //개최 시기
    private Integer turn;

    //잔디더트
    private String ground;

    //거리
    private Integer distance;

    //동일 이름 레이스
    @Column(nullable = false)
    private String victoryGroupKey;

    protected Race() {}

    public Race(
            String name,
            Grade grade,
            Integer month,
            Integer turn,
            String ground,
            Integer distance,
            String victoryGroupKey
    ) {
        this.name = name;
        this.grade = grade;
        this.month = month;
        this.turn = turn;
        this.ground = ground;
        this.distance = distance;
        this.victoryGroupKey = victoryGroupKey;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Grade getGrade() {
        return grade;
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
}
