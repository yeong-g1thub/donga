package com.springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "aptitudes",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"character_id", "type"}
        )
    }
)

public class Aptitude {
	public enum Type {
        TURF,
        DIRT,
        SPRINT,
        MILE,
        MEDIUM,
        LONG
    }

    public enum Rank {
        S, A, B, C, D, E, F, G
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "rank_value", nullable = false)
    private Rank rank;

    protected Aptitude() {}

    public Aptitude(Character character, Type type, Rank rank) {
        this.character = character;
        this.type = type;
        this.rank = rank;
    }

    public Type getType() {
        return type;
    }

    public Rank getRank() {
        return rank;
    }

    public void changeRank(Rank rank) {
        this.rank = rank;
    }
}
