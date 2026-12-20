package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

public final class GameField {
    private final Obstacle[] obstacles;

    public GameField(Obstacle... obstacles) {
        this.obstacles = obstacles.clone();
    }

    public boolean isFree(GridPoint2 cell) {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.occupies(cell)) {
                return false;
            }
        }

        return true;
    }
}