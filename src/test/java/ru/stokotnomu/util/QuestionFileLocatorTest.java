package ru.stokotnomu.util;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class QuestionFileLocatorTest {
    @Test void locatesExistingProjectQuestionFile() {
        assertTrue(Files.isRegularFile(QuestionFileLocator.locate()));
        assertEquals("questions.txt", QuestionFileLocator.locate().getFileName().toString());
    }
}
