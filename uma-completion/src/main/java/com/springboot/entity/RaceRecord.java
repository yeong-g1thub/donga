package com.springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "race_records",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "character_id",
                "victory_group_key"
            }
        )
    }
)

public class RaceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @Column(name = "victory_group_key", nullable = false)
    private String victoryGroupKey;

    @Column(nullable = false)
    private boolean won;

    protected RaceRecord() {}

    public RaceRecord(
            Character character,
            String victoryGroupKey,
            boolean won
    ) {
        this.character = character;
        this.victoryGroupKey = victoryGroupKey;
        this.won = won;
    }

    public String getVictoryGroupKey() {
        return victoryGroupKey;
    }

    public boolean isWon() {
        return won;
    }

    public void changeWon(boolean won) {
        this.won = won;
    }
}
