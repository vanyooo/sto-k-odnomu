package ru.stokotnomu.util;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QuestionFileLocator {
    private QuestionFileLocator() { }

    public static Path locate() {
        Path workingDirectoryFile = Path.of("questions.txt").toAbsolutePath();
        if (Files.isRegularFile(workingDirectoryFile)) return workingDirectoryFile;
        try {
            Path codeLocation = Path.of(QuestionFileLocator.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path applicationDirectory = Files.isDirectory(codeLocation) ? codeLocation : codeLocation.getParent();
            if (applicationDirectory != null) {
                Path packagedFile = applicationDirectory.resolve("questions.txt");
                if (Files.isRegularFile(packagedFile)) return packagedFile;
            }
        } catch (URISyntaxException | SecurityException ignored) {
            // Ниже будет возвращён стандартный путь, чтобы загрузчик показал понятную ошибку.
        }
        return workingDirectoryFile;
    }
}
