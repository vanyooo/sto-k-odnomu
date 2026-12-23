package ru.stokotnomu.questions;

import ru.stokotnomu.model.Answer;
import ru.stokotnomu.model.Question;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TextQuestionRepository implements QuestionRepository {
    private final Path path;
    public TextQuestionRepository(Path path) { this.path = path; }

    @Override public List<Question> load() throws QuestionLoadException {
        final List<String> lines;
        try { lines = Files.readAllLines(path, StandardCharsets.UTF_8); }
        catch (IOException e) { throw new QuestionLoadException("Не удалось прочитать файл вопросов: " + path, e); }
        List<Question> result = new ArrayList<>();
        String questionText = null; boolean reverse = false; boolean answerSection = false; List<Answer> answers = new ArrayList<>();
        String answerText = null; int people = -1; List<String> synonyms = List.of();
        int lineNo = 0;
        try {
            for (String raw : lines) {
                lineNo++; String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (line.equals("QUESTION")) { if (questionText != null) throw error(lineNo, "предыдущий вопрос не завершён"); questionText = null; answerSection = false; reverse = false; answers = new ArrayList<>(); continue; }
                if (line.equals("ANSWER")) {
                    if (questionText == null) throw error(lineNo, "ответ находится вне вопроса");
                    if (answerText != null) answers.add(new Answer(answerText, people, synonyms));
                    answerText = null; people = -1; synonyms = List.of(); answerSection = true; continue;
                }
                if (line.equals("END")) {
                    if (answerText != null) { answers.add(new Answer(answerText, people, synonyms)); answerText = null; }
                    if (questionText == null || answers.size() != 6) throw error(lineNo, "вопрос должен содержать ровно 6 ответов");
                    result.add(new Question(questionText, reverse, answers)); questionText = null; answerSection = false; continue;
                }
                int separator = line.indexOf('='); if (separator < 1) throw error(lineNo, "ожидалась запись key=value");
                String key = line.substring(0, separator).trim(); String value = line.substring(separator + 1).trim();
                switch (key) {
                    case "text" -> { if (answerSection) answerText = value; else questionText = value; }
                    case "people" -> people = Integer.parseInt(value);
                    case "reverse" -> reverse = Boolean.parseBoolean(value);
                    case "synonyms" -> synonyms = value.isBlank() ? List.of() : List.of(value.split("\\s*;\\s*"));
                    default -> throw error(lineNo, "неизвестное поле: " + key);
                }
            }
            if (questionText != null) throw error(lineNo, "файл закончился до END");
        } catch (NumberFormatException e) { throw new QuestionLoadException("Строка " + lineNo + ": people должно быть числом", e); }
          catch (IllegalArgumentException e) { throw new QuestionLoadException("Строка " + lineNo + ": " + e.getMessage(), e); }
        return List.copyOf(result);
    }
    private QuestionLoadException error(int line, String message) { return new QuestionLoadException("Строка " + line + ": " + message); }
}
