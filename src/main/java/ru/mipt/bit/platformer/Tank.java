package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static com.badlogic.gdx.math.MathUtils.clamp;
import static com.badlogic.gdx.math.MathUtils.isEqual;

/** Domain. Контекст шаблона «Состояние». Делегирует текущему состоянию правила движения и стрельбы. */
public final class Tank implements Obstacle {
    private final float stepDurationSeconds;
    private final GridPoint2 position;
    private final GridPoint2 destination;

    private final int maxHealth;
    private int health;
    private TankState state;
    private Direction facing = Direction.RIGHT;
    private float movementProgress = 1f;

    public Tank(int x, int y, float stepDurationSeconds) {
        this(x, y, stepDurationSeconds, 100);
    }

    public Tank(int x, int y, float stepDurationSeconds, int health) {
        if (health < 0) {
            throw new IllegalArgumentException("Starting health must be non-negative");
        }
        this.maxHealth = health;
        this.health = health;
        changeState(DamageState.forHealth(health, maxHealth));
        if (!Float.isFinite(stepDurationSeconds) || stepDurationSeconds <= 0f) {
            throw new IllegalArgumentException(
                    "Step duration must be a positive finite number of seconds"
            );
        }

        this.stepDurationSeconds = stepDurationSeconds;
        position = new GridPoint2(x, y);
        destination = new GridPoint2(position);
    }

    public void tryMove(Direction direction, Predicate<GridPoint2> isCellFree) {
        if (isDestroyed() || isMoving()) {
            return;
        }

        facing = direction;
        GridPoint2 next = direction.nextCell(position);

        if (isCellFree.test(next)) {
            destination.set(next);
            movementProgress = 0f;
        }
    }

    /** Позволяет объектам уровня назначить особое состояние до следующего попадания. */
    void changeState(TankState next) {
        state = Objects.requireNonNull(next);
    }

    public boolean canShoot() {
        return !isDestroyed() && state.canShoot();
    }

    public void shoot(int damage, Consumer<Bullet> register) {
        if (canShoot()) {
            register.accept(new Bullet(this, damage));
        }
    }

    void takeHit(Bullet bullet) {
        if (!isDestroyed()) {
            health -= bullet.getDamage();
            changeState(DamageState.forHealth(health, maxHealth));
        }
    }

    public int getHealth() {
        return health;
    }

    public float getHealthFraction() {
        return maxHealth == 0 ? 0f : Math.max(health, 0) / (float) maxHealth;
    }

    public boolean isDestroyed() {
        return health < 0;
    }

    public void update(float deltaTime) {
        movementProgress = clamp(
                movementProgress + deltaTime / state.stepDuration(stepDurationSeconds), 0f, 1f
        );

        if (isEqual(movementProgress, 1f)) {
            movementProgress = 1f;
            position.set(destination);
        }
    }

    public boolean isMoving() {
        return movementProgress < 1f;
    }

    @Override
    public boolean occupies(GridPoint2 cell) {
        return position.equals(cell) || destination.equals(cell);
    }

    public GridPoint2 getPosition() {
        return new GridPoint2(position);
    }

    public GridPoint2 getDestination() {
        return new GridPoint2(destination);
    }

    public Direction getFacing() {
        return facing;
    }

    public float getMovementProgress() {
        return movementProgress;
    }
}
