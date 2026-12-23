package ru.stokotnomu.controller;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.stokotnomu.model.ScoreBoard;

public final class ResultsController {
    private final Stage stage; private final ScoreBoard scoreBoard;
    public ResultsController(Stage stage, ScoreBoard scoreBoard) { this.stage = stage; this.scoreBoard = scoreBoard; }

    public Parent createView() {
        int first = scoreBoard.first().score(); int second = scoreBoard.second().score();
        String winner = first == second ? "Ничья" : first > second ? "Победила команда «" + scoreBoard.first().name() + "»" : "Победила команда «" + scoreBoard.second().name() + "»";
        VBox root = new VBox(14); root.setPadding(new Insets(30));
        root.getChildren().addAll(new Label("Итоги партии"), new Label(scoreBoard.first().name() + ": " + first), new Label(scoreBoard.second().name() + ": " + second), new Label(winner));
        return root;
    }
}
