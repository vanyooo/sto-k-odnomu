package ru.stokotnomu.controller;

import javafx.geometry.Insets;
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
    private final Stage stage; private final GameEngine engine; private final GameSession session; private final List<Question> questions; private final Label bank = new Label(); private final Label strikes = new Label(); private final Label info = new Label(); private final Button[] answerButtons = new Button[6];
    private final ComboBox<Question> questionSelect = new ComboBox<>(); private final ComboBox<RoundType> roundTypeSelect = new ComboBox<>();
    private final Label firstScoreValue = new Label(); private final Label secondScoreValue = new Label();
    private Team activeTeam;
    public MainGameController(Stage stage, GameEngine engine, List<Question> questions) { this.stage = stage; this.engine = engine; this.questions = questions; this.session = new GameSession(engine, questions); }
    private int firstPlayer; private int secondPlayer;
    public Parent createView() {
        session.start(); activeTeam = session.activeTeam();
        BorderPane root = new BorderPane(); root.setPadding(new Insets(20)); root.setFocusTraversable(true);
        root.getStyleClass().add("app-background");
        Button reverse = new Button("Игра наоборот");
        reverse.setOnAction(event -> stage.getScene().setRoot(new ReverseGameController(stage, questionSelect.getValue(), activeTeam, this::showMain).createView()));
        Button big = new Button("Большая игра");
        big.setOnAction(event -> {
            try { stage.getScene().setRoot(new BigGameController(stage, questions, activeTeam, this::showMain).createView()); }
            catch (IllegalArgumentException error) { info.setText(error.getMessage()); }
        });
        questionSelect.getItems().setAll(session.unusedQuestions()); if (!questionSelect.getItems().isEmpty()) questionSelect.setValue(questionSelect.getItems().get(0)); questionSelect.setCellFactory(list -> new ListCell<>() { @Override protected void updateItem(Question item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? "" : item.text()); } }); questionSelect.setButtonCell(new ListCell<>() { @Override protected void updateItem(Question item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? "" : item.text()); } });
        roundTypeSelect.getItems().setAll(RoundType.values()); roundTypeSelect.setValue(RoundType.SIMPLE);
        Button nextRound = new Button("Начать выбранный раунд"); nextRound.setOnAction(event -> startSelectedRound());
        Button finish = new Button("Завершить партию"); finish.setOnAction(event -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Завершить текущую партию?", ButtonType.YES, ButtonType.NO);
            confirmation.setHeaderText("Подтверждение завершения");
            confirmation.showAndWait().filter(ButtonType.YES::equals).ifPresent(button -> { session.finish(); stage.getScene().setRoot(new ResultsController(stage, engine.scoreBoard()).createView()); });
        });
        Label captains = new Label("Капитаны: " + captainName(engine.scoreBoard().first()) + " / " + captainName(engine.scoreBoard().second()));
        Label questionLabel = new Label(engine.round().question().text()); questionLabel.getStyleClass().add("question-title");
        bank.getStyleClass().add("bank-label"); strikes.getStyleClass().add("strike-label");
        HBox scoreRow = new HBox(16, scorePanel(engine.scoreBoard().first()), scorePanel(engine.scoreBoard().second()));
        VBox top = new VBox(8, questionLabel, scoreRow, bank, strikes, info, captains, new HBox(8, reverse, big), new Label("Следующий вопрос и тип раунда:"), questionSelect, roundTypeSelect, new HBox(8, nextRound, finish)); top.getStyleClass().add("control-panel"); root.setTop(top);
        GridPane board = new GridPane(); board.setHgap(10); board.setVgap(10);
        for (int i = 0; i < 6; i++) { final int index = i; answerButtons[i] = new Button("Ответ " + (i + 1)); answerButtons[i].setPrefWidth(360); answerButtons[i].getStyleClass().add("answer-card"); answerButtons[i].setOnAction(e -> open(index)); board.add(answerButtons[i], i % 2, i / 2); }
        root.setCenter(board);
        TextField answer = new TextField(); answer.setPromptText("Ответ участника"); Button submit = new Button("Проверить"); submit.setOnAction(e -> { engine.submitAnswer(answer.getText()); answer.clear(); refresh(); });
        Button strike = new Button("Засчитать промах"); strike.setOnAction(e -> { engine.addManualStrike(); refresh(); });
        Button award = new Button("Передать фонд активной команде"); award.setOnAction(e -> { engine.awardBankTo(engine.round().activeTeam()); refresh(); });
        Button finishRound = new Button("Завершить раунд"); finishRound.setOnAction(e -> { try { int points = engine.finishRound(); info.setText("Раунд завершён, начислено: " + points); refresh(); } catch (IllegalStateException error) { info.setText(error.getMessage()); } });
        TextField opponentAnswer = new TextField(); opponentAnswer.setPromptText("Ответ соперников после 3 промахов"); Button opponent = new Button("Проверить ответ соперников"); opponent.setOnAction(e -> { try { boolean accepted = engine.opponentChoosesAnswer(opponentAnswer.getText(), otherTeam()); info.setText(accepted ? "Соперники забрали фонд" : "Ответ соперников не найден"); refresh(); } catch (IllegalStateException error) { info.setText(error.getMessage()); } });
        Button firstPlus = new Button("+10 " + engine.scoreBoard().first().name()); firstPlus.setOnAction(e -> { engine.changeScore(engine.scoreBoard().first(), 10); refresh(); });
        Button firstMinus = new Button("-10"); firstMinus.setOnAction(e -> { engine.changeScore(engine.scoreBoard().first(), -10); refresh(); });
        Button secondPlus = new Button("+10 " + engine.scoreBoard().second().name()); secondPlus.setOnAction(e -> { engine.changeScore(engine.scoreBoard().second(), 10); refresh(); });
        Button secondMinus = new Button("-10"); secondMinus.setOnAction(e -> { engine.changeScore(engine.scoreBoard().second(), -10); refresh(); });
        HBox controls = new HBox(8, answer, submit, strike, award, finishRound, opponentAnswer, opponent, firstPlus, firstMinus, secondPlus, secondMinus); controls.getStyleClass().add("control-panel"); root.setBottom(controls);
        root.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.A) {
                firstPlayer = (firstPlayer % 5) + 1;
                info.setText("К столу выходит игрок " + firstPlayer + " команды " + engine.scoreBoard().first().name());
            } else if (event.getCode() == KeyCode.L) {
                secondPlayer = (secondPlayer % 5) + 1;
                info.setText("К столу выходит игрок " + secondPlayer + " команды " + engine.scoreBoard().second().name());
            }
        });
        refresh(); root.requestFocus(); return root;
    }
    private void open(int index) { engine.openAnswer(index); refresh(); }
    private Team otherTeam() { return activeTeam == engine.scoreBoard().first() ? engine.scoreBoard().second() : engine.scoreBoard().first(); }
    private String captainName(Team team) { return team.players().stream().filter(Player::captain).map(Player::name).findFirst().orElse("не выбран"); }
    private VBox scorePanel(Team team) { Label name = new Label(team.name()); name.getStyleClass().add("score-name"); Label value = team == engine.scoreBoard().first() ? firstScoreValue : secondScoreValue; value.setText(String.valueOf(team.score())); value.getStyleClass().add("score-value"); VBox panel = new VBox(name, value); panel.getStyleClass().add("score-panel"); return panel; }
    private void startSelectedRound() { if (questionSelect.getValue() == null) { info.setText("Не осталось несыгранных вопросов"); return; } try { session.startNextRound(questionSelect.getValue(), roundTypeSelect.getValue()); activeTeam = session.activeTeam(); stage.getScene().setRoot(createView()); } catch (IllegalStateException error) { info.setText(error.getMessage()); } }
    private void showMain() { stage.getScene().setRoot(createView()); }
    private void refresh() {
        Round round = engine.round(); bank.setText("Фонд: " + round.bank()); strikes.setText("Промахи: " + "X ".repeat(round.strikes())); info.setText(engine.scoreBoard().first().name() + ": " + engine.scoreBoard().first().score() + " | " + engine.scoreBoard().second().name() + ": " + engine.scoreBoard().second().score()); firstScoreValue.setText(String.valueOf(engine.scoreBoard().first().score())); secondScoreValue.setText(String.valueOf(engine.scoreBoard().second().score()));
        for (int i = 0; i < 6; i++) { answerButtons[i].setText(round.isOpened(i) ? round.question().answers().get(i).text() + " — " + round.question().answers().get(i).people() : "Ответ " + (i + 1)); answerButtons[i].setDisable(round.isOpened(i)); }
    }
}
