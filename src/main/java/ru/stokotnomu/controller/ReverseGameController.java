package ru.stokotnomu.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.stokotnomu.game.ReverseGameService;
import ru.stokotnomu.game.TimerService;
import ru.stokotnomu.model.Question;
import ru.stokotnomu.model.Team;

import java.time.Duration;

public final class ReverseGameController {
    private final Stage stage; private final Question question; private final Team team; private final Runnable onBack;
    private final Label timerLabel = new Label(); private final Label resultLabel = new Label();
    private final TimerService timer = new TimerService();
    private final TextField answerField = new TextField(); private boolean timeExpired;

    public ReverseGameController(Stage stage, Question question, Team team, Runnable onBack) { this.stage = stage; this.question = question; this.team = team; this.onBack = onBack; }

    public Parent createView() {
        VBox root = new VBox(12); root.setPadding(new Insets(20));
        root.getChildren().addAll(new Label("Игра наоборот"), new Label(question.text()), timerLabel,
                new Label("Введите ответ участника и проверьте его вручную:"), answerField);
        Button check = new Button("Проверить ответ"); check.setOnAction(event -> checkAnswer()); root.getChildren().add(check);
        for (int i = 0; i < 6; i++) {
            final int position = i;
            Button button = new Button((i + 1) + ". ответ — " + new ReverseGameService(team).pointsForPosition(i) + " очков");
            button.setOnAction(event -> award(position)); root.getChildren().add(button);
        }
        Button back = new Button("Вернуться к табло"); back.setOnAction(event -> { timer.stop(); onBack.run(); });
        root.getChildren().addAll(resultLabel, back);
        startTimer();
        return root;
    }

    private void award(int position) {
        if (timeExpired) return;
        int points = new ReverseGameService(team).award(position);
        resultLabel.setText("Начислено: " + points + ". Счёт команды: " + team.score());
        timer.stop();
    }

    private void checkAnswer() {
        if (timeExpired) { resultLabel.setText("Время вышло"); return; }
        int position = new ReverseGameService(team).findAnswerPosition(question, answerField.getText());
        if (position < 0) resultLabel.setText("Ответ не найден среди вариантов"); else award(position);
    }

    private void startTimer() {
        timer.start(Duration.ofSeconds(20), seconds -> Platform.runLater(() -> timerLabel.setText("Обсуждение: " + seconds + " сек.")),
                () -> Platform.runLater(() -> { timeExpired = true; timerLabel.setText("Время вышло"); answerField.setDisable(true); }));
    }
}
