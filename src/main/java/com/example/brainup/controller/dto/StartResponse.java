package com.example.brainup.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class StartResponse {
    private UUID playerId;
}
