package com.example.brainup.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class Player {
    private UUID id;
    private String name;
    private int score = 0;
    private boolean active = true;

    public Player(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
    }
}
