package filehandling;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

// Parent class: everything that CSVHandler and ReportHandler have in common.
public abstract class FileExporter {

    private static final String FOLDER = "exports";

    // Each child class describes itself (method overriding).
    public abstract String getDescription();

    protected Path createPath(String fileName) throws IOException {
        Files.createDirectories(Paths.get(FOLDER));
        return Paths.get(FOLDER, fileName);
    }

    protected Path writeLines(String fileName, List<String> lines) throws IOException {
        Path path = createPath(fileName);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
        return path;
    }
}
