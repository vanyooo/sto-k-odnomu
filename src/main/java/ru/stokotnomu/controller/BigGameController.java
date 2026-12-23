package ru.stokotnomu.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.stokotnomu.game.BigGameService;
import ru.stokotnomu.game.TimerService;
import ru.stokotnomu.model.Question;
import ru.stokotnomu.model.Team;

import java.awt.Toolkit;
import java.time.Duration;
import java.util.List;

public final class BigGameController {
    private final Stage stage; private final List<Question> questions; private final BigGameService service; private final Runnable onBack; private final Team team;
    private final TimerService timer = new TimerService(); private final Label timerLabel = new Label(); private final Label status = new Label();
    private final Label questionLabel = new Label(); private final Label scoreLabel = new Label("Очки: 0");
    private final TextField answerField = new TextField(); private final TextField pointsField = new TextField(); private int questionIndex; private boolean firstPlayer = true; private boolean lastWasFirst; private boolean hasUnscoredAnswer; private boolean timeExpired;

    public BigGameController(Stage stage, List<Question> questions, Team team, Runnable onBack) {
        if (questions.size() < 5) throw new IllegalArgumentException("Для большой игры нужно минимум 5 вопросов");
        this.stage = stage; this.questions = questions.subList(0, 5); this.service = new BigGameService(5); this.team = team; this.onBack = onBack;
    }

    public Parent createView() {
        VBox root = new VBox(12); root.setPadding(new Insets(20));
        Button submit = new Button("Зафиксировать ответ"); submit.setOnAction(event -> submit());
        pointsField.setPromptText("Очки за ответ"); Button award = new Button("Начислить очки"); award.setOnAction(event -> awardPoints());
        questionLabel.setText(questionText());
        Button back = new Button("Вернуться к табло"); back.setOnAction(event -> { timer.stop(); onBack.run(); });
        root.getChildren().addAll(new Label("Большая игра"), new Label("Ответы проверяет ведущий вручную."), timerLabel, questionLabel, answerField, submit, pointsField, award, scoreLabel, status, back);
        startTimer(); return root;
    }

    private String questionText() { return "Вопрос " + (questionIndex + 1) + ": " + questions.get(questionIndex).text(); }

    private void submit() {
        if (timeExpired) { status.setText("Время вышло — ответ уже нельзя изменить"); return; }
        BigGameService.Result result = firstPlayer ? service.recordFirstAnswer(answerField.getText()) : service.recordSecondAnswer(answerField.getText());
        if (result == BigGameService.Result.EMPTY) { status.setText("Введите ответ"); return; }
        if (result == BigGameService.Result.REPEAT) { Toolkit.getDefaultToolkit().beep(); status.setText("Повтор ответа первого игрока!"); }
        else status.setText(firstPlayer ? "Ответ первого игрока принят" : "Ответ второго игрока принят");
        answerField.clear(); timer.stop(); lastWasFirst = firstPlayer; hasUnscoredAnswer = true;
        if (firstPlayer) { firstPlayer = false; startTimer(); }
        else if (++questionIndex < 5) { firstPlayer = true; questionLabel.setText(questionText()); startTimer(); }
        else { status.setText("Большая игра завершена: ответы зафиксированы"); answerField.setDisable(true); }
    }

    private void awardPoints() {
        if (!hasUnscoredAnswer) { status.setText("Сначала зафиксируйте ответ"); return; }
        try {
            int points = Integer.parseInt(pointsField.getText().trim()); service.addPoints(lastWasFirst, points); team.addScore(points); hasUnscoredAnswer = false; pointsField.clear();
            scoreLabel.setText("Очки: " + service.totalPoints() + " (первый: " + service.firstPoints() + ", второй: " + service.secondPoints() + ")");
        } catch (NumberFormatException error) { status.setText("Очки должны быть целым числом"); }
          catch (IllegalArgumentException error) { status.setText(error.getMessage()); }
    }

    private void startTimer() {
        long seconds = firstPlayer ? 20 : 30;
        timeExpired = false;
        timer.start(Duration.ofSeconds(seconds), value -> Platform.runLater(() -> timerLabel.setText("Осталось: " + value + " сек.")),
                () -> Platform.runLater(() -> { timeExpired = true; answerField.setDisable(true); status.setText("Время вышло — ведущий фиксирует ответ вручную"); }));
    }
}
