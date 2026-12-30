package ru.mipt.bit.platformer;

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

/** Application. Реализует входной порт {@link GameSession}, формирует команды и обновляет модель. */
public final class TankSimulation implements GameSession {
    private static final int SHOT_DAMAGE = 50;
    private final PlayerInput input;
    private final List<Tree> trees = new ArrayList<>();
    private final Map<Tank, TankController> controllers = new LinkedHashMap<>();
    private final Queue<Runnable> commands = new ArrayDeque<>();
    private final GameField field;
    private final Tank player;

    public TankSimulation(LevelLayout layout, int botCount, float stepDurationSeconds,
                          PlayerInput input, Random random) {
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

        this.input = input;
        input.bindMovement(direction -> requestMove(player, direction));
        input.bindShot(() -> requestShot(player));
        for (Tank tank : tanks) {
            if (tank != player) {
                controllers.put(tank, new RandomTankController(tank, field::isFree, random,
                        direction -> requestMove(tank, direction), () -> requestShot(tank)));
            }
        }
    }

    @Override
    public void enqueue(Runnable command) {
        commands.add(command);
    }

    @Override
    public void tick(float seconds) {
        handleControls();
        update(seconds);
    }

    private void requestMove(Tank tank, Direction direction) {
        if (!tank.isDestroyed()) {
            enqueue(new MoveCommand(tank, direction, field::isFree));
        }
    }

    public void requestShot(Tank tank) {
        if ((tank == player || controllers.containsKey(tank)) && tank.canShoot()) {
            enqueue(new ShootCommand(tank, SHOT_DAMAGE, field::addBullet));
        }
    }

    public void collectCommands() {
        // Global shortcuts must still work when only bots are left.
        input.poll();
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
