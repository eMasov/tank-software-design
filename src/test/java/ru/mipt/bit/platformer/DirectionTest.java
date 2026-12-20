package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DirectionTest {
    @Test
    public void directionsDefineNeighbourAndRotation() {
        check(Direction.UP, 2, 4, 90f);
        check(Direction.LEFT, 1, 3, -180f);
        check(Direction.DOWN, 2, 2, -90f);
        check(Direction.RIGHT, 3, 3, 0f);
    }

    private void check(Direction direction, int x, int y, float degrees) {
        GridPoint2 start = new GridPoint2(2, 3);
        assertEquals(new GridPoint2(x, y), direction.nextCell(start));
        assertEquals(new GridPoint2(2, 3), start);
        assertEquals(degrees, direction.getAngle(), 0f);
    }
}
