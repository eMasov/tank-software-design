package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TreeTest {

    @Test
    public void treeOccupiesItsCell() {
        Tree tree = new Tree(1, 3);

        assertTrue(tree.occupies(new GridPoint2(1, 3)));
    }

    @Test
    public void treeLeavesNeighbouringCellsFree() {
        Tree tree = new Tree(1, 3);

        assertFalse(tree.occupies(new GridPoint2(1, 2)));
        assertFalse(tree.occupies(new GridPoint2(2, 3)));
    }

    @Test
    public void changingReturnedPositionDoesNotMoveTree() {
        Tree tree = new Tree(1, 3);

        GridPoint2 position = tree.getPosition();
        position.set(5, 6);

        assertTrue(tree.occupies(new GridPoint2(1, 3)));
        assertFalse(tree.occupies(new GridPoint2(5, 6)));
    }
}