package ru.stokotnomu.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.stokotnomu.game.GameEngine;
import ru.stokotnomu.model.Question;

import java.util.List;

public final class RulesController {
    private final Stage stage; private final GameEngine engine; private final List<Question> questions;
    public RulesController(Stage stage, GameEngine engine, List<Question> questions) { this.stage = stage; this.engine = engine; this.questions = questions; }

    public Parent createView() {
        VBox content = new VBox(12); content.setPadding(new Insets(28)); content.setMaxWidth(900); content.setAlignment(Pos.TOP_LEFT);
        Label title = new Label("Правила игры"); title.getStyleClass().add("app-title");
        Label rules = new Label("""
                1. В каждой команде пять игроков. Перед началом ведущий регистрирует команды, игроков и капитанов.

                2. В начале вопроса к кнопкам выходят по одному игроку от каждой команды. Первый, кто нажал A или L, отвечает первым.

                3. Если первый ответ правильный, второй игрок получает возможность ответить. Команда с более популярным правильным ответом получает ход.

                4. Если первый ответ неверный, отвечает второй игрок. Если оба ответа неверны, фиксируется промах и к кнопкам выходят следующие игроки обеих команд.

                5. Ведущий может открыть ответ вручную, засчитать промах, передать фонд и скорректировать счёт.

                6. После трёх промахов соперники называют один ответ. При совпадении с закрытым ответом они забирают весь фонд.

                7. Игра наоборот: обсуждение длится 20 секунд, очки за позиции — 15, 30, 60, 120, 180 и 240.

                8. Большая игра: два участника отвечают на пять одинаковых вопросов. Первый получает 20 секунд, второй — 30 секунд.
                """);
        rules.setWrapText(true); rules.getStyleClass().add("rules-text");
        Button start = new Button("Перейти к табло"); start.getStyleClass().add("control-button"); start.setOnAction(event -> stage.getScene().setRoot(new MainGameController(stage, engine, questions).createView()));
        content.getChildren().addAll(title, rules, start);
        ScrollPane scroll = new ScrollPane(content); scroll.setFitToWidth(true); scroll.getStyleClass().add("rules-scroll");
        return scroll;
    }
}
