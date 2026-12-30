package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Infrastructure. Адаптер выходного порта {@link LevelSource}, генерирует случайную карту. */
public final class RandomLevelSource implements LevelSource {
    private final int width;
    private final int height;
    private final int treeCount;
    private final Random random;

    public RandomLevelSource(int width, int height, int treeCount, Random random) {
        if (width <= 0 || height <= 0 || (long) width * height > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid level dimensions");
        }
        if (treeCount < 0 || treeCount >= width * height) {
            throw new IllegalArgumentException("Leave at least one free cell for the player");
        }
        this.width = width;
        this.height = height;
        this.treeCount = treeCount;
        this.random = random;
    }

    @Override
    public LevelLayout load() {
        List<GridPoint2> cells = new ArrayList<>(width * height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells.add(new GridPoint2(x, y));
            }
        }
        Collections.shuffle(cells, random);
        return new LevelLayout(width, height, cells.get(0), cells.subList(1, treeCount + 1));
    }
}
