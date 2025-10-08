package com.example.brainup.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alternative {
    private UUID id;
    private String text;
    private boolean correct;
}
