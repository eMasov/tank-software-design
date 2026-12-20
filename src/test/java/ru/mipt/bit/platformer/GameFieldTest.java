package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameFieldTest {
    @Test
    public void treeBlocksOnlyItsOwnCell() {
        GameField field = new GameField(new Tree(4, 2));
        assertFalse(field.isFree(new GridPoint2(4, 2)));
        assertTrue(field.isFree(new GridPoint2(4, 3)));
    }
}
