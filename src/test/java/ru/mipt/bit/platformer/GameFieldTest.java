package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameFieldTest {

    @Test
    public void emptyFieldHasFreeCells() {
        GameField field = new GameField(10, 8);

        assertTrue(field.isFree(new GridPoint2(1, 3)));
    }

    @Test
    public void fieldChecksEveryObstacle() {
        Tree tree = new Tree(1, 3);
        Obstacle wall = cell -> cell.x == 4 && cell.y == 3;
        GameField field = new GameField(10, 8, tree, wall);

        assertFalse(field.isFree(new GridPoint2(1, 3)));
        assertFalse(field.isFree(new GridPoint2(4, 3)));
        assertTrue(field.isFree(new GridPoint2(2, 3)));
    }
}