package ru.stokotnomu.controller;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.stokotnomu.model.*;
import ru.stokotnomu.questions.TextQuestionRepository;
import ru.stokotnomu.questions.QuestionLoadException;
import ru.stokotnomu.game.GameEngine;
import ru.stokotnomu.util.QuestionFileLocator;
import java.nio.file.Path;
import java.util.ArrayList;

public final class SetupController {
    private final Stage stage;
    public SetupController(Stage stage) { this.stage = stage; }

    public Parent createView() {
        VBox root = new VBox(10); root.setPadding(new Insets(20));
        root.getStyleClass().add("control-panel");
        TextField firstName = new TextField("Команда 1"); TextField secondName = new TextField("Команда 2");
        TextField players = new TextField(); players.setPromptText("10 имён через запятую");
        TextField captains = new TextField(); captains.setPromptText("Номера капитанов: например 1, 6");
        Label status = new Label("Введите 10 имён и номера капитанов (1–5 и 6–10).");
        Button start = new Button("Начать игру"); start.setDefaultButton(true);
        start.setOnAction(event -> {
            try {
                String[] names = players.getText().split(","); if (names.length != 10) throw new IllegalArgumentException("Нужно ввести ровно 10 имён через запятую");
                String[] captainNumbers = captains.getText().split(","); if (captainNumbers.length != 2) throw new IllegalArgumentException("Укажите двух капитанов через запятую");
                int firstCaptain = Integer.parseInt(captainNumbers[0].trim()); int secondCaptain = Integer.parseInt(captainNumbers[1].trim());
                if (firstCaptain < 1 || firstCaptain > 5 || secondCaptain < 6 || secondCaptain > 10) throw new IllegalArgumentException("Номера капитанов должны быть 1–5 и 6–10");
                Team first = new Team(firstName.getText()); Team second = new Team(secondName.getText());
                for (int i = 0; i < 10; i++) (i < 5 ? first : second).addPlayer(new Player(names[i].trim(), i + 1 == firstCaptain || i + 1 == secondCaptain));
                var questions = new TextQuestionRepository(QuestionFileLocator.locate()).load(); if (questions.isEmpty()) throw new QuestionLoadException("Файл вопросов пуст");
                MainGameController game = new MainGameController(stage, new GameEngine(first, second), questions);
                stage.getScene().setRoot(game.createView());
            } catch (Exception e) { status.setText("Ошибка: " + e.getMessage()); }
        });
        Label title = new Label("Настройка партии"); title.getStyleClass().add("app-title");
        root.getChildren().addAll(title, new Label("Название первой команды"), firstName, new Label("Название второй команды"), secondName, new Label("Игроки 1–5 первой команды, затем 6–10 второй"), players, new Label("Номера капитанов"), captains, start, status);
        return root;
    }
}
