package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ShootingTest {
    private final Tank shooter = new Tank(0, 0, 0.4f, 2);

    private Tank facingLeft(int x) {
        Tank tank = new Tank(x, 0, 0.4f, 2);
        tank.tryMove(Direction.LEFT, cell -> false);
        return tank;
    }

    @Test
    public void commandUsesDirectionAtExecutionAndBulletKeepsIt() {
        GameField field = new GameField(4, 4, shooter);
        ShootCommand shot = new ShootCommand(shooter, 2, field::addBullet);
        shooter.tryMove(Direction.UP, cell -> false);
        assertTrue(field.getBullets().isEmpty());
        shot.run();
        Bullet bullet = field.getBullets().get(0);
        assertEquals(2, bullet.getDamage());
        assertEquals(new GridPoint2(0, 1), bullet.getPosition());
        shooter.tryMove(Direction.RIGHT, cell -> false);
        field.update(Bullet.STEP_SECONDS);
        assertEquals(Direction.UP, bullet.getDirection());
        assertEquals(new GridPoint2(0, 2), bullet.getPosition());
        field.update(1f);
        assertTrue(field.getBullets().isEmpty());
    }

    @Test
    public void adjacentTankSurvivesZeroButDisappearsBelowZero() {
        Tank target = new Tank(1, 0, 0.4f, 3);
        GameField field = new GameField(4, 1, shooter, target);
        shooter.shoot(3, field::addBullet);
        assertTrue(field.getBullets().isEmpty());
        assertEquals(0, target.getHealth());
        assertFalse(field.isFree(target.getPosition()));
        ShootCommand queued = new ShootCommand(target, 1, field::addBullet);
        shooter.shoot(1, field::addBullet);
        assertEquals(-1, target.getHealth());
        assertTrue(field.isFree(target.getPosition()));
        assertFalse(field.getTanks().contains(target));
        queued.run();
        target.tryMove(Direction.RIGHT, field::isFree);
        assertFalse(target.isMoving());
        assertTrue(field.getBullets().isEmpty());
    }

    @Test
    public void longFrameCannotSkipTreeOrDamageTankBehindIt() {
        Tank target = new Tank(5, 0, 0.4f, 2);
        GameField field = new GameField(8, 1, shooter, new Tree(3, 0), target);
        shooter.shoot(10, field::addBullet);
        field.update(1f);
        assertTrue(field.getBullets().isEmpty());
        assertFalse(field.isFree(new GridPoint2(3, 0)));
        assertEquals(2, target.getHealth());
    }

    @Test
    public void shootingAtEdgeCreatesNoOffMapProjectile() {
        GameField field = new GameField(1, 1, shooter);
        shooter.shoot(1, field::addBullet);
        assertTrue(field.getBullets().isEmpty());
    }

    @Test
    public void twoBulletsCanMeetAtSpawnInOneCellOrBetweenCells() {
        for (int x : new int[]{2, 4, 3}) {
            Tank right = facingLeft(x);
            GameField field = new GameField(x + 1, 1, shooter, right);
            shooter.shoot(1, field::addBullet);
            right.shoot(1, field::addBullet);
            field.update(Bullet.STEP_SECONDS);
            assertTrue(field.getBullets().isEmpty());
            assertEquals(2, right.getHealth());
            assertEquals(2, shooter.getHealth());
        }
    }

    @Test
    public void staggeredShotsCollideWhileMovingInOppositeDirections() {
        Tank right = facingLeft(5);
        GameField field = new GameField(6, 1, shooter, right);
        shooter.shoot(1, field::addBullet);
        field.update(Bullet.STEP_SECONDS / 2);
        right.shoot(1, field::addBullet);
        field.update(1f);
        assertTrue(field.getBullets().isEmpty());
        assertEquals(2, right.getHealth());
        assertEquals(2, shooter.getHealth());
    }

    @Test
    public void movingShooterDoesNotHitItself() {
        GameField field = new GameField(6, 1, shooter);
        shooter.tryMove(Direction.RIGHT, field::isFree);
        shooter.shoot(1, field::addBullet);
        assertEquals(new GridPoint2(1, 0), field.getBullets().get(0).getPosition());
        field.update(0.5f);
        assertEquals(2, shooter.getHealth());
    }

    @Test
    public void movingIntoAnExistingBulletConsumesItOnce() {
        Tank target = new Tank(2, 0, 0.4f, 2);
        GameField field = new GameField(5, 1, shooter, target);
        shooter.shoot(1, field::addBullet);
        target.tryMove(Direction.LEFT, field::isFree);
        field.update(0.5f);
        assertEquals(1, target.getHealth());
        assertTrue(field.getBullets().isEmpty());
    }

    @Test
    public void deathFreesBothReservedCells() {
        Tank target = new Tank(2, 0, 0.4f, 2);
        GameField field = new GameField(5, 1, shooter, target);
        target.tryMove(Direction.RIGHT, field::isFree);
        shooter.shoot(3, field::addBullet);
        field.update(Bullet.STEP_SECONDS);
        assertTrue(target.isDestroyed());
        assertTrue(field.isFree(new GridPoint2(2, 0)));
        assertTrue(field.isFree(new GridPoint2(3, 0)));
    }

    @Test
    public void rejectsInvalidSettings() {
        List<Bullet> shots = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> shooter.shoot(0, shots::add));
        assertThrows(IllegalArgumentException.class, () -> new Tank(0, 0, 0.4f, -1));
        assertTrue(shots.isEmpty());
    }
}
