package ru.stokotnomu.questions;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class TextQuestionRepositoryTest {
    @Test void loadsSixAnswers() throws Exception {
        Path file = Files.createTempFile("questions", ".txt");
        Files.writeString(file, "QUESTION\ntext=Q\n" + "ANSWER\ntext=A\npeople=1\n".repeat(6) + "END\n");
        var questions = new TextQuestionRepository(file).load();
        assertEquals(1, questions.size()); assertEquals(6, questions.get(0).answers().size());
    }
    @Test void rejectsWrongAnswerCount() throws Exception {
        Path file = Files.createTempFile("questions", ".txt"); Files.writeString(file, "QUESTION\ntext=Q\nEND\n");
        assertThrows(QuestionLoadException.class, () -> new TextQuestionRepository(file).load());
    }
}
