package tictracktoe.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class FileStatsRepository implements StatsRepository {
    private final Path filePath;

    public FileStatsRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath must not be null");
    }

    @Override
    public GameStats load() {
        if (!Files.exists(filePath)) {
            return GameStats.empty();
        }
        int xWins = 0;
        int oWins = 0;
        int draws = 0;
        try {
            for (String line : Files.readAllLines(filePath)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || !trimmed.contains("=")) {
                    continue;
                }
                String[] parts = trimmed.split("=", 2);
                int value = Integer.parseInt(parts[1].trim());
                switch (parts[0].trim()) {
                    case "xWins" -> xWins = value;
                    case "oWins" -> oWins = value;
                    case "draws" -> draws = value;
                    default -> { }
                }
            }
            return new GameStats(xWins, oWins, draws);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load stats from " + filePath, e);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Corrupted stats file at " + filePath, e);
        }
    }

    @Override
    public void save(GameStats stats) {
        Objects.requireNonNull(stats, "stats must not be null");
        String content = String.join(System.lineSeparator(),
                "xWins=" + stats.xWins(),
                "oWins=" + stats.oWins(),
                "draws=" + stats.draws()
        ) + System.lineSeparator();
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save stats to " + filePath, e);
        }
    }
}