package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public final class TankSimulation {
    private static final int SHOT_DAMAGE = 50;
    private final KeyboardHandler keyboard;
    private final List<Tree> trees = new ArrayList<>();
    private final Map<Tank, TankController> controllers = new LinkedHashMap<>();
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
        List<Tank> tanks = new ArrayList<>();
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

        this.keyboard = keyboard;
        keyboard.bindMovement(direction -> requestMove(player, direction));
        keyboard.onPress(() -> requestShot(player), Keys.SPACE);
        for (Tank tank : tanks) {
            if (tank != player) {
                controllers.put(tank, new RandomTankController(tank, field::isFree, random,
                        direction -> requestMove(tank, direction), () -> requestShot(tank)));
            }
        }
    }

    public void bindKeyPress(int key, Runnable command) {
        keyboard.onPress(() -> commands.add(command), key);
    }

    private void requestMove(Tank tank, Direction direction) {
        if (!tank.isDestroyed()) {
            commands.add(new MoveCommand(tank, direction, field::isFree));
        }
    }

    public void requestShot(Tank tank) {
        if ((tank == player || controllers.containsKey(tank)) && !tank.isDestroyed()) {
            commands.add(new ShootCommand(tank, SHOT_DAMAGE, field::addBullet));
        }
    }

    public void collectCommands() {
        // Global shortcuts must still work when only bots are left.
        keyboard.poll();
        controllers.keySet().removeIf(Tank::isDestroyed);
        controllers.values().forEach(TankController::poll);
    }

    public void executeCommands() {
        while (!commands.isEmpty()) {
            commands.remove().run();
        }
    }

    public void handleControls() {
        collectCommands();
        executeCommands();
    }

    public void update(float deltaTime) {
        field.update(deltaTime);
        controllers.keySet().removeIf(Tank::isDestroyed);
        for (TankController controller : controllers.values()) {
            controller.update(deltaTime);
        }
    }

    public GameField getField() {
        return field;
    }

    public Tank getPlayer() {
        return player;
    }

    public List<Tank> getTanks() {
        return field.getTanks();
    }

    public List<Tree> getTrees() {
        return Collections.unmodifiableList(trees);
    }
}
