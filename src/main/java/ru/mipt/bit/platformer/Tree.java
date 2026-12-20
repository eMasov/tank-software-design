package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

public final class Tree {
    private final GridPoint2 position;

    public Tree(int x, int y) {
        position = new GridPoint2(x, y);
    }

    public boolean occupies(GridPoint2 cell) {
        return position.equals(cell);
    }

    public GridPoint2 getPosition() {
        return new GridPoint2(position);
    }
}