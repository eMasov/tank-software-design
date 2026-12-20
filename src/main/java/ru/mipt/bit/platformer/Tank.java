package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import static com.badlogic.gdx.math.MathUtils.clamp;
import static com.badlogic.gdx.math.MathUtils.isEqual;

public final class Tank {
    private static final float STEP_DURATION_SECONDS = 0.4f;

    private final GridPoint2 position;
    private final GridPoint2 destination;
    private Direction facing = Direction.RIGHT;
    private float movementProgress = 1f;

    public Tank(int x, int y) {
        position = new GridPoint2(x, y);
        destination = new GridPoint2(position);
    }

    public void tryMove(Direction direction, GameField field) {
        if (movementProgress < 1f) {
            return;
        }

        facing = direction;
        GridPoint2 next = direction.nextCell(position);
        if (field.isFree(next)) {
            destination.set(next);
            movementProgress = 0f;
        }
    }

    public void update(float deltaTime) {
        movementProgress = clamp(movementProgress + deltaTime / STEP_DURATION_SECONDS, 0f, 1f);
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
