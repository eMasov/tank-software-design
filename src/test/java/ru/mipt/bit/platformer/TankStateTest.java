package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

public class TankStateTest {
    private static final float EPSILON = 0.00001f;
    private final Tank attacker = new Tank(0, 0, 1f);

    private void checkBehavior(int initial, int remaining, float duration, boolean armed) {
        Tank tank = new Tank(1, 0, 1f, initial);
        if (initial > remaining) {
            attacker.shoot(initial - remaining, tank::takeHit);
        }
        List<Bullet> shots = new ArrayList<>();
        tank.shoot(1, shots::add);
        assertEquals(armed, tank.canShoot());
        assertEquals(armed ? 1 : 0, shots.size());

        tank.tryMove(Direction.RIGHT, cell -> true);
        tank.update(duration / 2);
        assertEquals(0.5f, tank.getMovementProgress(), EPSILON);
        tank.update(duration / 2);
        assertEquals(new GridPoint2(2, 0), tank.getPosition());
    }

    @Test
    public void lightTankKeepsFullSpeedAboveSeventyPercent() {
        checkBehavior(100, 100, 1f, true);
        checkBehavior(100, 71, 1f, true);
    }

    @Test
    public void bothThresholdsBelongToMediumState() {
        checkBehavior(100, 70, 2f, true);
        checkBehavior(100, 15, 2f, true);
    }

    @Test
    public void heavyTankCanMoveButCannotFireEvenAtZero() {
        checkBehavior(100, 14, 3f, false);
        checkBehavior(100, 0, 3f, false);
        checkBehavior(0, 0, 3f, false);
    }

    @Test
    public void thresholdsUseOriginalHealthAndDoNotRoundPercentages() {
        checkBehavior(80, 57, 1f, true);
        checkBehavior(80, 56, 2f, true);
        checkBehavior(80, 12, 2f, true);
        checkBehavior(80, 11, 3f, false);
        checkBehavior(200, 141, 1f, true);
        checkBehavior(200, 29, 3f, false);
    }

    @Test
    public void hitsChangeSpeedWithoutResettingStepOrReleasingCells() {
        Tank tank = new Tank(1, 0, 1f);
        GameField field = new GameField(3, 1, attacker, tank);
        tank.tryMove(Direction.RIGHT, field::isFree);
        field.update(0.25f);
        attacker.shoot(30, field::addBullet);
        field.update(0.5f);
        assertEquals(0.5f, tank.getMovementProgress(), EPSILON);
        attacker.shoot(60, field::addBullet);
        field.update(0.75f);
        assertEquals(0.75f, tank.getMovementProgress(), EPSILON);
        assertFalse(field.isFree(new GridPoint2(1, 0)));
        assertFalse(field.isFree(new GridPoint2(2, 0)));
        field.update(0.75f);
        assertTrue(field.isFree(new GridPoint2(1, 0)));
        assertEquals(new GridPoint2(2, 0), tank.getPosition());
    }

    @Test
    public void shotQueuedBeforeDamageIsCheckedAgainAtExecution() {
        Tank tank = new Tank(1, 0, 1f);
        List<Bullet> shots = new ArrayList<>();
        ShootCommand shot = new ShootCommand(tank, 1, shots::add);
        attacker.shoot(90, tank::takeHit);
        shot.run();
        assertTrue(shots.isEmpty());
    }

    @Test
    public void customStateCanSpeedUpMovementUntilTheNextHit() {
        Tank tank = new Tank(1, 0, 1f);
        tank.changeState(normalDuration -> normalDuration / 2);
        tank.tryMove(Direction.RIGHT, cell -> true);
        tank.update(0.25f);
        assertEquals(0.5f, tank.getMovementProgress(), EPSILON);

        attacker.shoot(50, tank::takeHit);
        tank.update(0.5f);
        assertEquals(0.75f, tank.getMovementProgress(), EPSILON);
    }

    @Test
    public void heavyBotMovesInsteadOfAttemptingToShoot() {
        Tank tank = new Tank(1, 0, 1f);
        attacker.shoot(90, tank::takeHit);
        Random chooseShot = new Random() {
            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        };
        List<Direction> moves = new ArrayList<>();
        RandomTankController bot = new RandomTankController(tank,
                cell -> cell.equals(new GridPoint2(2, 0)), chooseShot, moves::add,
                () -> fail("Heavy bot requested a shot"));
        bot.poll();
        assertEquals(1, moves.size());
        assertEquals(Direction.RIGHT, moves.get(0));
    }
}
