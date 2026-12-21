package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class RandomTankController implements TankController {
    private final Tank tank;
    private final Predicate<GridPoint2> isFree;
    private final Random random;
    private final Consumer<Direction> requestMove;

    public RandomTankController(Tank tank, Predicate<GridPoint2> isFree, Random random,
                                Consumer<Direction> requestMove) {
        this.tank = tank;
        this.isFree = isFree;
        this.random = random;
        this.requestMove = requestMove;
    }

    @Override
    public void poll() {
        if (tank.isMoving()) {
            return;
        }

        GridPoint2 position = tank.getPosition();
        List<Direction> available = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (isFree.test(direction.nextCell(position))) {
                available.add(direction);
            }
        }
        if (!available.isEmpty()) {
            requestMove.accept(available.get(random.nextInt(available.size())));
        }
    }
}
