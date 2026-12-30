package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

/** Domain. Снаряд хранит направление, урон и положение между шагами. */
public final class Bullet {
    public static final float STEP_SECONDS = 0.125f;

    private final Tank owner;
    private final Direction direction;
    private final int damage;
    private final GridPoint2 position;
    private float elapsed;

    Bullet(Tank owner, int damage) {
        if (damage <= 0) {
            throw new IllegalArgumentException("Bullet damage must be positive");
        }
        this.owner = owner;
        this.damage = damage;
        direction = owner.getFacing();
        position = direction.nextCell(owner.getPosition());
    }

    public GridPoint2 getPosition() {
        return new GridPoint2(position);
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDamage() {
        return damage;
    }

    boolean canHit(Obstacle obstacle) {
        // A firing tank may still reserve the cell in front of it.
        return obstacle != owner && obstacle.occupies(position);
    }

    float timeToNextCell() {
        return STEP_SECONDS - elapsed;
    }

    // The field advances all bullets to the same point in time before resolving hits.
    void advance(float seconds) {
        elapsed += seconds;
        if (elapsed >= STEP_SECONDS) {
            elapsed -= STEP_SECONDS;
            position.set(direction.nextCell(position));
        }
    }
}
