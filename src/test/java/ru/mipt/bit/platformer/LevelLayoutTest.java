package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class LevelLayoutTest {
    @Test
    public void layoutOwnsItsCoordinates() {
        GridPoint2 start = new GridPoint2(0, 0);
        List<GridPoint2> trees = new ArrayList<>();
        trees.add(new GridPoint2(1, 0));
        LevelLayout layout = new LevelLayout(2, 1, start, trees);

        start.set(8, 8);
        trees.get(0).set(9, 9);
        trees.clear();
        layout.getPlayerStart().set(7, 7);
        layout.getTreePositions().get(0).set(6, 6);
        assertEquals(new GridPoint2(0, 0), layout.getPlayerStart());
        assertEquals(new GridPoint2(1, 0), layout.getTreePositions().get(0));
    }
}
