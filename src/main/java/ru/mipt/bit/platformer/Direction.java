package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

/** Domain. Значение направления задаёт смещение клетки и угол поворота. */
public enum Direction {
    UP(0, 1, 90f),
    LEFT(-1, 0, -180f),
    DOWN(0, -1, -90f),
    RIGHT(1, 0, 0f);

    private final GridPoint2 offset;
    private final float rotation;

    Direction(int dx, int dy, float rotation) {
        this.offset = new GridPoint2(dx, dy);
        this.rotation = rotation;
    }

    public GridPoint2 nextCell(GridPoint2 current) {
        return new GridPoint2(current).add(offset);
    }

    public float getAngle() {
        return rotation;
    }
}
