package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.function.Predicate;

/** A movement request. Occupancy is checked when the request is executed. */
public final class MoveCommand implements Runnable {
    private final Tank tank;
    private final Direction direction;
    private final Predicate<GridPoint2> isFree;

    public MoveCommand(Tank tank, Direction direction, Predicate<GridPoint2> isFree) {
        this.tank = tank;
        this.direction = direction;
        this.isFree = isFree;
    }

    @Override
    public void run() {
        tank.tryMove(direction, isFree);
    }
}
