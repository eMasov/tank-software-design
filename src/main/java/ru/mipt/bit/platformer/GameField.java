package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

public final class GameField {
    private final Tree tree;

    public GameField(Tree tree) {
        this.tree = tree;
    }

    public boolean isFree(GridPoint2 cell) {
        return !tree.occupies(cell);
    }

    public Tree getTree() {
        return tree;
    }
}
