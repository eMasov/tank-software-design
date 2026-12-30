package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

/** Domain. Неподвижное препятствие, занимающее одну клетку. */
public final class Tree implements Obstacle {
    private final GridPoint2 position;

    public Tree(int x, int y) {
        position = new GridPoint2(x, y);
    }

    @Override
    public boolean occupies(GridPoint2 cell) {
        return position.equals(cell);
    }

    public GridPoint2 getPosition() {
        return new GridPoint2(position);
    }
}