package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class TankTest {
    private static final Predicate<GridPoint2> ALL_CELLS_FREE = cell -> true;
    private static final float EPSILON = 0.0001f;

    @Test
    public void tankFinishesCurrentStepBeforeAcceptingAnother() {
        Tank tank = new Tank(1, 1, 0.4f);
        assertEquals(Direction.RIGHT, tank.getFacing());

        tank.tryMove(Direction.UP, ALL_CELLS_FREE);
        tank.update(0.2f);
        tank.tryMove(Direction.LEFT, ALL_CELLS_FREE);

        assertEquals(Direction.UP, tank.getFacing());
        assertEquals(new GridPoint2(1, 1), tank.getPosition());
        assertEquals(new GridPoint2(1, 2), tank.getDestination());
        assertEquals(0.5f, tank.getMovementProgress(), EPSILON);

        tank.update(0.3f);

        assertEquals(new GridPoint2(1, 2), tank.getPosition());
        assertEquals(1f, tank.getMovementProgress(), 0f);

        tank.tryMove(Direction.LEFT, ALL_CELLS_FREE);

        assertEquals(new GridPoint2(0, 2), tank.getDestination());
        assertEquals(0f, tank.getMovementProgress(), 0f);
    }

    @Test
    public void blockedCellStopsMovementButAllowsTurn() {
        Tank tank = new Tank(1, 2, 0.4f);
        GridPoint2 blockedCell = new GridPoint2(1, 3);

        tank.tryMove(Direction.UP, cell -> !blockedCell.equals(cell));

        assertEquals(Direction.UP, tank.getFacing());
        assertEquals(new GridPoint2(1, 2), tank.getPosition());
        assertEquals(tank.getPosition(), tank.getDestination());
        assertEquals(1f, tank.getMovementProgress(), 0f);
    }

    @Test
    public void eachTankUsesItsOwnStepDuration() {
        Tank fasterTank = new Tank(0, 0, 0.4f);
        Tank slowerTank = new Tank(0, 0, 0.8f);

        fasterTank.tryMove(Direction.RIGHT, ALL_CELLS_FREE);
        slowerTank.tryMove(Direction.RIGHT, ALL_CELLS_FREE);

        fasterTank.update(0.2f);
        slowerTank.update(0.2f);

        assertEquals(0.5f, fasterTank.getMovementProgress(), EPSILON);
        assertEquals(0.25f, slowerTank.getMovementProgress(), EPSILON);
    }

    @Test
    public void stepDurationMustBePositiveAndFinite() {
        float[] invalidDurations = {
                0f, -0.4f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY
        };

        for (float duration : invalidDurations) {
            assertThrows(IllegalArgumentException.class, () -> new Tank(0, 0, duration));
        }
    }
}