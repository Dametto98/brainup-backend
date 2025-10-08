package com.example.brainup.service;

import com.example.brainup.model.Player;
import com.example.brainup.model.Question;
import com.example.brainup.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class QuizService {

    private static final Logger logger = LoggerFactory.getLogger(QuizService.class);

    private final QuizRepository quizRepository;
    private final CopyOnWriteArrayList<SseEmitter> adminEmitters = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<UUID, SseEmitter> playerEmitters = new ConcurrentHashMap<>();

    public QuizService(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    public void addAdminEmitter(SseEmitter emitter) {
        adminEmitters.add(emitter);
        emitter.onCompletion(() -> adminEmitters.remove(emitter));
        emitter.onTimeout(() -> adminEmitters.remove(emitter));
    }

    private void sendEventToAdmins(String eventName, Object data) {
        adminEmitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException e) {
                adminEmitters.remove(emitter);
            }
        });
    }

    public void addPlayerEmitter(UUID playerId, SseEmitter emitter) {
        // --- LINHA DE DIAGNÓSTICO ADICIONADA ---
        logger.info(">>> Jogador {} conectou ao seu canal de perguntas. <<<", playerId);
        playerEmitters.put(playerId, emitter);
        emitter.onCompletion(() -> playerEmitters.remove(playerId));
        emitter.onTimeout(() -> playerEmitters.remove(playerId));
    }

    public void sendQuestionToPlayers(Integer questionIndex) {
        quizRepository.getQuestionByIndex(questionIndex).ifPresent(question -> {
            logger.info("Enviando pergunta '{}' para {} jogadores.", question.getText(), playerEmitters.size());
            playerEmitters.values().forEach(emitter -> {
                try {
                    emitter.send(SseEmitter.event().name("quiz.question").data(question));
                } catch (IOException e) {
                    // Lidar com a remoção do emitter se houver erro
                }
            });
            sendEventToAdmins("question.sent", question);
        });
    }

    public Player createAndAddPlayer(String playerName) {
        Player newPlayer = new Player(playerName);
        quizRepository.addPlayer(newPlayer);
        sendEventToAdmins("player.joined", newPlayer);
        return newPlayer;
    }

    public void deactivatePlayer(UUID playerId) {
        quizRepository.findAndDeactivatePlayer(playerId)
                .ifPresent(player -> sendEventToAdmins("player.exited", player));
    }
}

