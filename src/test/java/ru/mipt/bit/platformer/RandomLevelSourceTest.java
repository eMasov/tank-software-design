package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class RandomLevelSourceTest {
    @Test
    public void playerAndTreesOccupyDistinctCellsInsideTheMap() {
        LevelLayout layout = new RandomLevelSource(3, 2, 5, new Random(42)).load();
        Set<GridPoint2> occupied = new HashSet<>(layout.getTreePositions());
        assertEquals(5, layout.getTreePositions().size());
        assertEquals(5, occupied.size());
        assertTrue(occupied.add(layout.getPlayerStart()));
        for (GridPoint2 cell : occupied) {
            assertTrue(cell.x >= 0 && cell.x < 3 && cell.y >= 0 && cell.y < 2);
        }
    }

    @Test
    public void sameSeedReproducesPlacement() {
        LevelLayout first = new RandomLevelSource(10, 8, 12, new Random(42)).load();
        LevelLayout second = new RandomLevelSource(10, 8, 12, new Random(42)).load();
        assertEquals(first.getPlayerStart(), second.getPlayerStart());
        assertEquals(first.getTreePositions(), second.getTreePositions());
    }

    @Test
    public void supportsOneCellWithNoTrees() {
        LevelLayout layout = new RandomLevelSource(1, 1, 0, new Random(42)).load();
        assertEquals(new GridPoint2(0, 0), layout.getPlayerStart());
        assertTrue(layout.getTreePositions().isEmpty());
    }

    @Test
    public void rejectsInvalidDimensionsAndObstacleCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomLevelSource(0, 2, 0, new Random(42)));
        assertThrows(IllegalArgumentException.class,
                () -> new RandomLevelSource(3, 2, 6, new Random(42)));
        assertThrows(IllegalArgumentException.class,
                () -> new RandomLevelSource(3, 2, -1, new Random(42)));
    }

    @Test
    public void randomArgumentSelectsGenerator() {
        assertTrue(GameDesktopLauncher.selectLevel(new String[]{"random"})
                instanceof RandomLevelSource);
        assertThrows(IllegalArgumentException.class,
                () -> GameDesktopLauncher.selectLevel(new String[]{"typo"}));
    }
}
