package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Application. Стратегия бота выбирает допустимое действие и передаёт запрос симуляции. */
public final class RandomTankController implements TankController {
    private static final float SHOT_PAUSE_SECONDS = 0.4f;
    private final Runnable requestShot;
    private float pause;
    private final Tank tank;
    private final Predicate<GridPoint2> isFree;
    private final Random random;
    private final Consumer<Direction> requestMove;

    public RandomTankController(Tank tank, Predicate<GridPoint2> isFree, Random random,
                                Consumer<Direction> requestMove) {
        this(tank, isFree, random, requestMove, null);
    }

    public RandomTankController(Tank tank, Predicate<GridPoint2> isFree, Random random,
                                Consumer<Direction> requestMove, Runnable requestShot) {
        this.requestShot = requestShot;
        this.tank = tank;
        this.isFree = isFree;
        this.random = random;
        this.requestMove = requestMove;
    }

    @Override
    public void update(float deltaTime) {
        pause = Math.max(0f, pause - deltaTime);
    }

    @Override
    public void poll() {
        if (tank.isDestroyed() || tank.isMoving() || pause > 0f) {
            return;
        }

        GridPoint2 position = tank.getPosition();
        List<Direction> available = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (isFree.test(direction.nextCell(position))) {
                available.add(direction);
            }
        }
        if (requestShot != null && tank.canShoot()
                && (available.isEmpty() || random.nextInt(4) == 3)) {
            requestShot.run();
            pause = SHOT_PAUSE_SECONDS;
        } else if (!available.isEmpty()) {
            requestMove.accept(available.get(random.nextInt(available.size())));
        }
    }
}
