package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

public final class GameField {
    private final int width;
    private final int height;
    private final Obstacle[] obstacles;

    public GameField(int width, int height, Obstacle... obstacles) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Field dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.obstacles = obstacles.clone();
    }

    public boolean isFree(GridPoint2 cell) {
        if (cell.x < 0 || cell.y < 0 || cell.x >= width || cell.y >= height) {
            return false;
        }
        for (Obstacle obstacle : obstacles) {
            if (obstacle.occupies(cell)) {
                return false;
            }
        }

        return true;
    }
}