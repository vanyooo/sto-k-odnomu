package ru.stokotnomu.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import ru.stokotnomu.game.GameEngine;
import ru.stokotnomu.game.GameSession;
import ru.stokotnomu.model.*;

import java.util.List;

public final class MainGameController {
    private final Stage stage; private final GameEngine engine; private final GameSession session; private final List<Question> questions;
    private final Label bank = new Label(); private final Label strikes = new Label(); private final Label info = new Label(); private final Label turnLabel = new Label("Текущий ход: нажмите A или L");
    private final Label firstScoreValue = new Label(); private final Label secondScoreValue = new Label();
    private final Button[] answerButtons = new Button[6]; private final ComboBox<Question> questionSelect = new ComboBox<>(); private final ComboBox<RoundType> roundTypeSelect = new ComboBox<>();
    private Team activeTeam; private Team answeringTeam; private Team faceoffFirstTeam; private int faceoffFirstAnswerIndex = -1; private boolean faceoffSecondRequired; private int firstPlayer; private int secondPlayer;

    public MainGameController(Stage stage, GameEngine engine, List<Question> questions) { this.stage = stage; this.engine = engine; this.questions = questions; this.session = new GameSession(engine, questions); }

    public Parent createView() {
        session.start(); activeTeam = session.activeTeam();
        BorderPane root = new BorderPane(); root.setPadding(new Insets(18)); root.getStyleClass().add("game-screen"); root.setFocusTraversable(true);
        root.setTop(createHeader()); root.setCenter(createAnswerBoard()); root.setBottom(createControlPanel());
        root.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> { if (event.getCode() == KeyCode.A) onBuzzer(engine.scoreBoard().first()); else if (event.getCode() == KeyCode.L) onBuzzer(engine.scoreBoard().second()); });
        refresh(); root.requestFocus(); return root;
    }

    private VBox createHeader() {
        Label title = new Label("СТО К ОДНОМУ"); title.getStyleClass().add("app-title"); title.setMaxWidth(Double.MAX_VALUE); title.setAlignment(Pos.CENTER);
        Label question = new Label(engine.round().question().text()); question.getStyleClass().add("question-title"); question.setMaxWidth(Double.MAX_VALUE); question.setAlignment(Pos.CENTER);
        VBox bankBox = new VBox(bank, strikes); bankBox.setAlignment(Pos.CENTER); bank.getStyleClass().add("bank-label"); strikes.getStyleClass().add("strike-label");
        HBox scoreRow = new HBox(30, scorePanel(engine.scoreBoard().first()), bankBox, scorePanel(engine.scoreBoard().second())); scoreRow.setAlignment(Pos.CENTER); scoreRow.getStyleClass().add("scoreboard");
        Label captains = new Label("Капитаны: " + captainName(engine.scoreBoard().first()) + " / " + captainName(engine.scoreBoard().second())); captains.getStyleClass().add("muted-label"); captains.setMaxWidth(Double.MAX_VALUE); captains.setAlignment(Pos.CENTER);
        Label buzzerHint = new Label("Выход к кнопкам: A — " + engine.scoreBoard().first().name() + " | L — " + engine.scoreBoard().second().name()); buzzerHint.getStyleClass().add("buzzer-hint"); buzzerHint.setMaxWidth(Double.MAX_VALUE); buzzerHint.setAlignment(Pos.CENTER);
        turnLabel.getStyleClass().add("turn-label"); turnLabel.setMaxWidth(Double.MAX_VALUE); turnLabel.setAlignment(Pos.CENTER);
        VBox header = new VBox(5, title, question, scoreRow, captains, buzzerHint, turnLabel); header.setAlignment(Pos.CENTER); header.getStyleClass().add("header-panel"); return header;
    }

    private StackPane createAnswerBoard() {
        VBox board = new VBox(9); board.setMaxWidth(720); board.setPrefWidth(720); board.setAlignment(Pos.CENTER); board.getStyleClass().add("answer-board");
        for (int i = 0; i < 6; i++) { final int index = i; Button answer = new Button("Ответ " + (i + 1)); answer.setMaxWidth(Double.MAX_VALUE); answer.setPrefHeight(58); answer.getStyleClass().add("answer-card"); answer.setOnAction(event -> open(index)); answerButtons[i] = answer; board.getChildren().add(answer); }
        StackPane centered = new StackPane(board); centered.setPadding(new Insets(12, 0, 12, 0)); return centered;
    }

    private VBox createControlPanel() {
        Button reverse = actionButton("Игра наоборот"); reverse.setOnAction(event -> stage.getScene().setRoot(new ReverseGameController(stage, engine.round().question(), activeTeam, this::showMain).createView()));
        Button big = actionButton("Большая игра"); big.setOnAction(event -> { try { stage.getScene().setRoot(new BigGameController(stage, questions, activeTeam, this::showMain).createView()); } catch (IllegalArgumentException error) { info.setText(error.getMessage()); } });
        questionSelect.getItems().setAll(session.unusedQuestions()); if (!questionSelect.getItems().isEmpty()) questionSelect.setValue(questionSelect.getItems().get(0)); questionSelect.setPrefWidth(340); questionSelect.setCellFactory(list -> questionCell()); questionSelect.setButtonCell(questionCell());
        roundTypeSelect.getItems().setAll(RoundType.values()); roundTypeSelect.setValue(RoundType.SIMPLE); roundTypeSelect.setPrefWidth(150);
        Button nextRound = actionButton("Начать выбранный раунд"); nextRound.setOnAction(event -> startSelectedRound()); Button finish = actionButton("Завершить партию"); finish.setOnAction(event -> finishGame());
        TextField answer = new TextField(); answer.setPromptText("Ответ участника"); answer.setPrefWidth(220); Button submit = actionButton("Проверить ответ"); submit.setOnAction(event -> { submitFaceoffAnswer(answer.getText()); answer.clear(); refresh(); });
        Button strike = actionButton("Засчитать промах"); strike.setOnAction(event -> { engine.addManualStrike(); refresh(); }); Button award = actionButton("Передать фонд"); award.setOnAction(event -> { engine.awardBankTo(engine.round().activeTeam()); refresh(); });
        Button finishRound = actionButton("Завершить раунд"); finishRound.setOnAction(event -> { try { int points = engine.finishRound(); info.setText("Раунд завершён, начислено: " + points); refresh(); } catch (IllegalStateException error) { info.setText(error.getMessage()); } });
        TextField opponentAnswer = new TextField(); opponentAnswer.setPromptText("Ответ соперников после 3 промахов"); opponentAnswer.setPrefWidth(280); Button opponent = actionButton("Проверить ответ соперников"); opponent.setOnAction(event -> { try { boolean accepted = engine.opponentChoosesAnswer(opponentAnswer.getText(), otherTeam()); info.setText(accepted ? "Соперники забрали фонд" : "Ответ соперников не найден"); refresh(); } catch (IllegalStateException error) { info.setText(error.getMessage()); } });
        Button firstPlus = actionButton("+10 " + engine.scoreBoard().first().name()); firstPlus.setOnAction(event -> { engine.changeScore(engine.scoreBoard().first(), 10); refresh(); }); Button firstMinus = actionButton("−10"); firstMinus.setOnAction(event -> { engine.changeScore(engine.scoreBoard().first(), -10); refresh(); });
        Button secondPlus = actionButton("+10 " + engine.scoreBoard().second().name()); secondPlus.setOnAction(event -> { engine.changeScore(engine.scoreBoard().second(), 10); refresh(); }); Button secondMinus = actionButton("−10"); secondMinus.setOnAction(event -> { engine.changeScore(engine.scoreBoard().second(), -10); refresh(); });
        ComboBox<String> teamSelect = new ComboBox<>(); teamSelect.getItems().addAll(engine.scoreBoard().first().name(), engine.scoreBoard().second().name()); teamSelect.setValue(activeTeam.name()); teamSelect.setPrefWidth(190);
        Button chooseTeam = actionButton("Выбрать команду"); chooseTeam.setOnAction(event -> { activeTeam = teamSelect.getValue().equals(engine.scoreBoard().first().name()) ? engine.scoreBoard().first() : engine.scoreBoard().second(); engine.setActiveTeam(activeTeam); resetFaceoff(); turnLabel.setText("Текущий ход: команда «" + activeTeam.name() + "»"); info.setText("Ведущий выбрал команду «" + activeTeam.name() + "»"); });
        HBox modes = controlRow(reverse, big); HBox next = controlRow(new Label("Выбор следующего вопроса:"), questionSelect, roundTypeSelect, nextRound, finish); HBox team = controlRow(new Label("Команда в ходе:"), teamSelect, chooseTeam); HBox answers = controlRow(answer, submit, strike, award, finishRound); HBox opponentRow = controlRow(opponentAnswer, opponent); HBox scoreControls = controlRow(new Label("Изменение очков:"), firstPlus, firstMinus, secondPlus, secondMinus);
        TitledPane scoreBlock = new TitledPane("1. Корректировка счёта", scoreControls); scoreBlock.setCollapsible(false);
        TitledPane answersBlock = new TitledPane("2. Управление ответами", new VBox(8, answers, opponentRow)); answersBlock.setCollapsible(false);
        TitledPane gameBlock = new TitledPane("3. Управление игрой", new VBox(8, modes, team, next)); gameBlock.setCollapsible(true); gameBlock.setExpanded(true);
        scoreBlock.setExpanded(false); answersBlock.setExpanded(false);
        VBox panel = new VBox(8, scoreBlock, answersBlock, gameBlock, info); panel.setAlignment(Pos.CENTER); panel.getStyleClass().add("control-panel");
        ScrollPane scroll = new ScrollPane(panel); scroll.setFitToWidth(true); scroll.setPrefViewportHeight(300); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); scroll.getStyleClass().add("control-scroll"); return new VBox(scroll);
    }

    private HBox controlRow(javafx.scene.Node... nodes) { HBox row = new HBox(8, nodes); row.setAlignment(Pos.CENTER); return row; }
    private ListCell<Question> questionCell() { return new ListCell<>() { @Override protected void updateItem(Question item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? "" : item.text()); } }; }
    private Button actionButton(String text) { Button button = new Button(text); button.setMinHeight(38); button.setMinWidth(120); button.setWrapText(true); button.getStyleClass().add("control-button"); return button; }
    private VBox scorePanel(Team team) { Label name = new Label(team.name()); name.getStyleClass().add("score-name"); Label value = team == engine.scoreBoard().first() ? firstScoreValue : secondScoreValue; value.setText(String.valueOf(team.score())); value.getStyleClass().add("score-value"); VBox panel = new VBox(name, value); panel.setAlignment(Pos.CENTER); panel.setMinWidth(190); panel.getStyleClass().add("score-panel"); return panel; }
    private void open(int index) { engine.openAnswer(index); refresh(); }
    private void onBuzzer(Team team) {
        if (answeringTeam != null) return;
        if (faceoffFirstTeam == null) {
            faceoffFirstTeam = team; answeringTeam = team;
            info.setText("Первым отвечает игрок команды «" + team.name() + "»"); turnLabel.setText("Текущий ответ: команда «" + team.name() + "»");
        } else if (faceoffSecondRequired && team != faceoffFirstTeam) {
            answeringTeam = team; info.setText("Теперь отвечает игрок команды «" + team.name() + "»"); turnLabel.setText("Текущий ответ: команда «" + team.name() + "»");
        }
    }
    private void submitFaceoffAnswer(String text) {
        if (answeringTeam == null) { info.setText("Сначала игрок должен нажать A или L"); return; }
        int answerIndex = engine.tryOpenAnswer(text);
        boolean correct = answerIndex >= 0;
        if (!faceoffSecondRequired) {
            if (correct) faceoffFirstAnswerIndex = answerIndex;
            faceoffSecondRequired = true; answeringTeam = null;
            info.setText(correct ? "Ответ верный. Ждём ответ игрока другой команды" : "Ответ неверный. Ждём ответ другой команды");
            return;
        }
        if (!correct) {
            engine.addManualStrike(); advancePlayers(); info.setText("Оба ответа неверны. Следующая пара игроков"); resetFaceoff(); return;
        }
        Team winner = answeringTeam;
        if (faceoffFirstAnswerIndex >= 0) {
            int firstPeople = engine.round().question().answers().get(faceoffFirstAnswerIndex).people();
            int secondPeople = engine.round().question().answers().get(answerIndex).people();
            if (firstPeople > secondPeople) winner = faceoffFirstTeam; else if (secondPeople > firstPeople) winner = answeringTeam;
        }
        activeTeam = winner; engine.setActiveTeam(winner); info.setText("Ход переходит команде «" + winner.name() + "»"); resetFaceoff();
    }
    private void advancePlayers() { firstPlayer = (firstPlayer % 5) + 1; secondPlayer = (secondPlayer % 5) + 1; }
    private void resetFaceoff() { answeringTeam = null; faceoffFirstTeam = null; faceoffFirstAnswerIndex = -1; faceoffSecondRequired = false; }
    private Team otherTeam() { return activeTeam == engine.scoreBoard().first() ? engine.scoreBoard().second() : engine.scoreBoard().first(); }
    private void startSelectedRound() { if (questionSelect.getValue() == null) { info.setText("Не осталось несыгранных вопросов"); return; } try { session.startNextRound(questionSelect.getValue(), roundTypeSelect.getValue()); activeTeam = session.activeTeam(); stage.getScene().setRoot(createView()); } catch (IllegalStateException error) { info.setText(error.getMessage()); } }
    private void finishGame() { Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Завершить текущую партию?", ButtonType.YES, ButtonType.NO); confirmation.setHeaderText("Подтверждение завершения"); confirmation.showAndWait().filter(ButtonType.YES::equals).ifPresent(button -> { session.finish(); stage.getScene().setRoot(new ResultsController(stage, engine.scoreBoard()).createView()); }); }
    private void showMain() { stage.getScene().setRoot(createView()); }
    private String captainName(Team team) { return team.players().stream().filter(Player::captain).map(Player::name).findFirst().orElse("не выбран"); }
    private void refresh() { Round round = engine.round(); bank.setText("Фонд: " + round.bank()); strikes.setText("Промахи: " + "X ".repeat(round.strikes())); firstScoreValue.setText(String.valueOf(engine.scoreBoard().first().score())); secondScoreValue.setText(String.valueOf(engine.scoreBoard().second().score())); for (int i = 0; i < 6; i++) { answerButtons[i].setText(round.isOpened(i) ? (i + 1) + ".  " + round.question().answers().get(i).text() + " — " + round.question().answers().get(i).people() : "Ответ " + (i + 1)); answerButtons[i].setDisable(round.isOpened(i)); answerButtons[i].getStyleClass().remove("answer-opened"); if (round.isOpened(i)) answerButtons[i].getStyleClass().add("answer-opened"); } }
}
