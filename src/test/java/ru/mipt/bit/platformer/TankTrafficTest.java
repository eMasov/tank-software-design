package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import static org.junit.Assert.*;

public class TankTrafficTest {
    @Test
    public void firstCommandWinsEvenWhenBothCommandsWereCreatedBeforeTheMove() {
        Tank left = new Tank(0, 0, 1f);
        Tank right = new Tank(2, 0, 1f);
        GameField field = new GameField(3, 1, left, right);
        MoveCommand a = new MoveCommand(left, Direction.RIGHT, field::isFree);
        MoveCommand b = new MoveCommand(right, Direction.LEFT, field::isFree);
        assertTrue(field.isFree(new GridPoint2(1, 0)));

        a.run();
        b.run();
        assertTrue(left.isMoving());
        assertFalse(right.isMoving());
        assertEquals(Direction.LEFT, right.getFacing());
        assertEquals(new GridPoint2(2, 0), right.getDestination());
        assertFalse(field.isFree(new GridPoint2(0, 0)));
        assertFalse(field.isFree(new GridPoint2(1, 0)));
    }

    @Test
    public void followingTankWaitsUntilLeaderCompletesItsStep() {
        Tank leader = new Tank(1, 0, 1f);
        Tank follower = new Tank(0, 0, 1f);
        GameField field = new GameField(3, 1, leader, follower);
        MoveCommand follow = new MoveCommand(follower, Direction.RIGHT, field::isFree);

        leader.tryMove(Direction.RIGHT, field::isFree);
        leader.update(0.5f);
        follow.run();
        assertFalse(follower.isMoving());
        assertFalse(field.isFree(new GridPoint2(1, 0)));
        assertFalse(field.isFree(new GridPoint2(2, 0)));

        leader.update(0.5f);
        assertTrue(field.isFree(new GridPoint2(1, 0)));
        assertFalse(field.isFree(new GridPoint2(2, 0)));
        follow.run();
        assertEquals(new GridPoint2(1, 0), follower.getDestination());
    }

    @Test
    public void tanksCannotSwapCells() {
        Tank a = new Tank(0, 0, 1f);
        Tank b = new Tank(1, 0, 1f);
        GameField field = new GameField(2, 1, a, b);
        a.tryMove(Direction.RIGHT, field::isFree);
        b.tryMove(Direction.LEFT, field::isFree);
        assertFalse(a.isMoving());
        assertFalse(b.isMoving());
    }

    @Test
    public void allFourEdgesBlockMovementButAllowTurning() {
        GameField field = new GameField(1, 1);
        Tank tank = new Tank(0, 0, 1f);
        for (Direction direction : Direction.values()) {
            tank.tryMove(direction, field::isFree);
            assertEquals(direction, tank.getFacing());
            assertFalse(tank.isMoving());
            assertEquals(new GridPoint2(0, 0), tank.getPosition());
        }
        GameField rectangle = new GameField(2, 3);
        assertTrue(rectangle.isFree(new GridPoint2(1, 2)));
        assertFalse(rectangle.isFree(new GridPoint2(2, 1)));
        assertFalse(rectangle.isFree(new GridPoint2(0, 3)));
        assertThrows(IllegalArgumentException.class, () -> new GameField(0, 1));
    }
}
