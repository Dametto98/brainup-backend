package com.example.brainup.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {
    private UUID id;
    private String text;
    private List<Alternative> alternatives;
}
