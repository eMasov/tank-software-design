package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.function.Predicate;

import static com.badlogic.gdx.math.MathUtils.clamp;
import static com.badlogic.gdx.math.MathUtils.isEqual;

public final class Tank {
    private final float stepDurationSeconds;
    private final GridPoint2 position;
    private final GridPoint2 destination;

    private Direction facing = Direction.RIGHT;
    private float movementProgress = 1f;

    public Tank(int x, int y, float stepDurationSeconds) {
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
        if (movementProgress < 1f) {
            return;
        }

        facing = direction;
        GridPoint2 next = direction.nextCell(position);

        if (isCellFree.test(next)) {
            destination.set(next);
            movementProgress = 0f;
        }
    }

    public void update(float deltaTime) {
        movementProgress = clamp(
                movementProgress + deltaTime / stepDurationSeconds, 0f, 1f
        );

        if (isEqual(movementProgress, 1f)) {
            movementProgress = 1f;
            position.set(destination);
        }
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