package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TankTest {
    private final GameField field = new GameField(new Tree(1, 3));

    @Test
    public void tankFinishesCurrentStepBeforeAcceptingAnother() {
        Tank tank = new Tank(1, 1);
        assertEquals(Direction.RIGHT, tank.getFacing());
        tank.tryMove(Direction.UP, field);
        tank.update(0.2f);
        tank.tryMove(Direction.LEFT, field);

        assertEquals(Direction.UP, tank.getFacing());
        assertEquals(new GridPoint2(1, 1), tank.getPosition());
        assertEquals(new GridPoint2(1, 2), tank.getDestination());
        assertEquals(0.5f, tank.getMovementProgress(), 0.0001f);

        tank.update(0.3f);
        assertEquals(new GridPoint2(1, 2), tank.getPosition());
        assertEquals(1f, tank.getMovementProgress(), 0f);
        tank.tryMove(Direction.LEFT, field);
        assertEquals(new GridPoint2(0, 2), tank.getDestination());
    }

    @Test
    public void treeBlocksStepButAllowsTurn() {
        Tank tank = new Tank(1, 2);
        tank.tryMove(Direction.UP, field);

        assertEquals(Direction.UP, tank.getFacing());
        assertEquals(new GridPoint2(1, 2), tank.getPosition());
        assertEquals(tank.getPosition(), tank.getDestination());
        assertEquals(1f, tank.getMovementProgress(), 0f);
    }
}
