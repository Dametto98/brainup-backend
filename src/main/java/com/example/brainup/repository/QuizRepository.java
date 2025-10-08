package com.example.brainup.repository;

import com.example.brainup.model.Alternative;
import com.example.brainup.model.Player;
import com.example.brainup.model.Question;
import com.example.brainup.model.Quiz;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class QuizRepository {

    private final Quiz quiz;

    public QuizRepository() {
        this.quiz = new Quiz();
        // Usamos uma lista thread-safe para os jogadores
        this.quiz.setPlayers(new CopyOnWriteArrayList<>());
        this.quiz.setQuestions(getSampleQuestions());
    }

    public List<Player> getPlayers() {
        return quiz.getPlayers();
    }

    public void addPlayer(Player player) {
        quiz.addPlayer(player);
    }

    public Optional<Player> findAndDeactivatePlayer(UUID playerId) {
        Optional<Player> playerOptional = quiz.getPlayers().stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst();

        playerOptional.ifPresent(player -> player.setActive(false));
        return playerOptional;
    }

    // MÉTODO QUE ESTAVA FALTANDO
    public Optional<Question> getQuestionByIndex(int index) {
        List<Question> questions = quiz.getQuestions();
        if (index >= 0 && index < questions.size()) {
            return Optional.of(questions.get(index));
        }
        return Optional.empty();
    }

    private List<Question> getSampleQuestions() {
        return List.of(
                new Question(
                        UUID.randomUUID(),
                        "Qual tag HTML é usada para criar um hyperlink?",
                        List.of(
                                new Alternative(UUID.randomUUID(), "<a>", true),
                                new Alternative(UUID.randomUUID(), "<link>", false),
                                new Alternative(UUID.randomUUID(), "<href>", false),
                                new Alternative(UUID.randomUUID(), "<p>", false)
                        )
                ),
                new Question(
                        UUID.randomUUID(),
                        "O que significa a sigla CSS?",
                        List.of(
                                new Alternative(UUID.randomUUID(), "Computer Style Sheets", false),
                                new Alternative(UUID.randomUUID(), "Creative Style Sheets", false),
                                new Alternative(UUID.randomUUID(), "Colorful Style Sheets", false),
                                new Alternative(UUID.randomUUID(), "Cascading Style Sheets", true)
                        )
                ),
                new Question(
                        UUID.randomUUID(),
                        "Qual propriedade CSS é usada para alterar a cor do texto de um elemento?",
                        List.of(
                                new Alternative(UUID.randomUUID(), "font-color", false),
                                new Alternative(UUID.randomUUID(), "text-color", false),
                                new Alternative(UUID.randomUUID(), "color", true),
                                new Alternative(UUID.randomUUID(), "background-color", false)
                        )
                )
        );
    }
}

