package com.example.brainup.controller;

import com.example.brainup.controller.dto.ExitRequest;
import com.example.brainup.controller.dto.StartRequest;
import com.example.brainup.controller.dto.StartResponse;
import com.example.brainup.model.Player;
import com.example.brainup.repository.QuizRepository;
import com.example.brainup.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
public class QuizController {

    private final QuizService quizService;
    private final QuizRepository quizRepository; // Para pegar a lista inicial de jogadores

    public QuizController(QuizService quizService, QuizRepository quizRepository) {
        this.quizService = quizService;
        this.quizRepository = quizRepository;
    }

    @PostMapping("/start")
    public ResponseEntity<StartResponse> startQuiz(@RequestBody StartRequest request) {
        Player newPlayer = quizService.createAndAddPlayer(request.getPlayerName());
        return ResponseEntity.ok(new StartResponse(newPlayer.getId()));
    }

    @PostMapping("/exit")
    public ResponseEntity<Void> exitQuiz(@RequestBody ExitRequest request) {
        quizService.deactivatePlayer(request.getPlayerId());
        return ResponseEntity.ok().build();
    }

    // --- Endpoints de Server-Sent Events (SSE) ---

    @GetMapping("/stream/admin")
    public SseEmitter streamAdminEvents() {
        SseEmitter emitter = new SseEmitter(3600_000L);
        quizService.addAdminEmitter(emitter);

        // Envia o estado atual de todos os jogadores assim que o admin se conecta
        try {
            emitter.send(SseEmitter.event().name("admin.connected").data(quizRepository.getPlayers()));
        } catch (Exception e) { /* Ignora se o cliente desconectar */ }

        return emitter;
    }

    // NOVO ENDPOINT PARA O JOGADOR SE CONECTAR
    @GetMapping("/stream/player/{playerId}")
    public SseEmitter streamPlayerEvents(@PathVariable UUID playerId) {
        SseEmitter emitter = new SseEmitter(3600_000L);
        quizService.addPlayerEmitter(playerId, emitter);
        return emitter;
    }

    // NOVO ENDPOINT PARA O ADMIN ENVIAR UMA PERGUNTA
    @PostMapping("/question/{questionId}")
    public ResponseEntity<Void> sendQuestion(@PathVariable Integer questionId) {
        // O frontend envia Q1 como 0, Q2 como 1, etc.
        quizService.sendQuestionToPlayers(questionId);
        return ResponseEntity.ok().build();
    }
}

