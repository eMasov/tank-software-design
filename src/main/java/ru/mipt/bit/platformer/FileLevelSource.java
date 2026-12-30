package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Infrastructure. Адаптер выходного порта {@link LevelSource}, читает карту из ресурсов. */
public final class FileLevelSource implements LevelSource {
    private final String resourcePath;

    public FileLevelSource(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    @Override
    public LevelLayout load() {
        InputStream input = FileLevelSource.class.getResourceAsStream(resourcePath);
        if (input == null) {
            throw new IllegalArgumentException("Level resource not found: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read level: " + resourcePath, e);
        }
    }

    static LevelLayout parse(BufferedReader reader) throws IOException {
        List<String> rows = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            rows.add(line);
        }
        if (rows.isEmpty() || rows.get(0).isEmpty()) {
            throw new IllegalArgumentException("Level must contain a non-empty first row");
        }

        int width = rows.get(0).length();
        GridPoint2 player = null;
        List<GridPoint2> trees = new ArrayList<>();
        for (int row = 0; row < rows.size(); row++) {
            String cells = rows.get(row);
            if (cells.length() != width) {
                throw new IllegalArgumentException("Wrong width at row " + (row + 1)
                        + ": expected " + width + ", got " + cells.length());
            }
            int y = rows.size() - 1 - row;
            for (int x = 0; x < width; x++) {
                char symbol = cells.charAt(x);
                switch (symbol) {
                    case '_':
                        break;
                    case 'T':
                        trees.add(new GridPoint2(x, y));
                        break;
                    case 'X':
                        if (player != null) {
                            throw invalidCell(row, x, "Duplicate player start");
                        }
                        player = new GridPoint2(x, y);
                        break;
                    default:
                        throw invalidCell(row, x, "Unknown symbol '" + symbol + "'");
                }
            }
        }
        if (player == null) {
            throw new IllegalArgumentException("Missing player start (X)");
        }
        return new LevelLayout(width, rows.size(), player, trees);
    }

    private static IllegalArgumentException invalidCell(int row, int column, String message) {
        return new IllegalArgumentException(message + " at row " + (row + 1)
                + ", column " + (column + 1));
    }
}
