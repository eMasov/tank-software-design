package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public final class TankSimulation {
    private final List<Tree> trees = new ArrayList<>();
    private final List<Tank> tanks = new ArrayList<>();
    private final List<TankController> controllers = new ArrayList<>();
    private final Queue<Runnable> commands = new ArrayDeque<>();
    private final GameField field;
    private final Tank player;

    public TankSimulation(LevelLayout layout, int botCount, float stepDurationSeconds,
                          KeyboardHandler keyboard, Random random) {
        if (botCount < 0) {
            throw new IllegalArgumentException("Bot count must not be negative");
        }

        List<GridPoint2> treeCells = layout.getTreePositions();
        for (GridPoint2 cell : treeCells) {
            trees.add(new Tree(cell.x, cell.y));
        }

        GridPoint2 start = layout.getPlayerStart();
        player = new Tank(start.x, start.y, stepDurationSeconds);
        tanks.add(player);

        Set<GridPoint2> taken = new HashSet<>(treeCells);
        taken.add(start);
        List<GridPoint2> freeCells = new ArrayList<>();
        for (int y = 0; y < layout.getHeight(); y++) {
            for (int x = 0; x < layout.getWidth(); x++) {
                GridPoint2 cell = new GridPoint2(x, y);
                if (!taken.contains(cell)) {
                    freeCells.add(cell);
                }
            }
        }
        Collections.shuffle(freeCells, random);
        for (int i = 0; i < Math.min(botCount, freeCells.size()); i++) {
            GridPoint2 cell = freeCells.get(i);
            tanks.add(new Tank(cell.x, cell.y, stepDurationSeconds));
        }

        List<Obstacle> obstacles = new ArrayList<>(trees);
        obstacles.addAll(tanks);
        field = new GameField(layout.getWidth(), layout.getHeight(),
                obstacles.toArray(new Obstacle[0]));

        keyboard.bindMovement(direction -> requestMove(player, direction));
        controllers.add(keyboard);
        for (Tank tank : tanks) {
            if (tank != player) {
                controllers.add(new RandomTankController(tank, field::isFree, random,
                        direction -> requestMove(tank, direction)));
            }
        }
    }

    private void requestMove(Tank tank, Direction direction) {
        commands.add(new MoveCommand(tank, direction, field::isFree));
    }

    public void handleControls() {
        for (TankController controller : controllers) {
            controller.poll();
        }
        // Earlier commands reserve their cells before the next request is checked.
        while (!commands.isEmpty()) {
            commands.remove().run();
        }
    }

    public void update(float deltaTime) {
        for (Tank tank : tanks) {
            tank.update(deltaTime);
        }
    }

    public Tank getPlayer() {
        return player;
    }

    public List<Tank> getTanks() {
        return Collections.unmodifiableList(tanks);
    }

    public List<Tree> getTrees() {
        return Collections.unmodifiableList(trees);
    }
}
