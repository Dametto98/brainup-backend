package com.example.brainup.controller.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ExitRequest {
    private UUID playerId;
}
