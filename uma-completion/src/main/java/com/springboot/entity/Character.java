package com.springboot.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "characters")

public class Character {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false)
	    private String name;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;

	    @OneToMany(mappedBy = "character",
	            cascade = CascadeType.ALL,
	            orphanRemoval = true)
	    private List<Aptitude> aptitudes = new ArrayList<>();

	    @OneToMany(mappedBy = "character",
	            cascade = CascadeType.ALL,
	            orphanRemoval = true)
	    private List<RaceRecord> records = new ArrayList<>();

	    protected Character() {}

	    public Character(String name, User user) {
	        this.name = name;
	        this.user = user;
	    }

	    public Long getId() {
	        return id;
	    }

	    public String getName() {
	        return name;
	    }

	    public User getUser() {
	        return user;
	    }

	    public void changeName(String name) {
	        this.name = name;
	    }
}
