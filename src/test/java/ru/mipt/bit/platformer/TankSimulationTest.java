package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class TankSimulationTest {
    private final Set<Integer> held = new HashSet<>();
    private final KeyboardHandler keyboard = new KeyboardHandler(held::contains, key -> false);

    @Test
    public void capsBotCountToFreeSpaceAndAvoidsTreesAndPlayer() {
        List<GridPoint2> trees = Arrays.asList(new GridPoint2(0, 0), new GridPoint2(1, 0));
        GridPoint2 start = new GridPoint2(2, 1);
        LevelLayout layout = new LevelLayout(3, 2, start, trees);
        TankSimulation game = new TankSimulation(layout, 10, 0.4f, keyboard, new Random(5));
        assertEquals(4, game.getTanks().size());
        assertEquals(2, game.getTrees().size());
        assertEquals(start, game.getPlayer().getPosition());

        Set<GridPoint2> occupied = new HashSet<>(trees);
        for (Tank tank : game.getTanks()) {
            GridPoint2 cell = tank.getPosition();
            assertTrue(cell.x >= 0 && cell.x < 3 && cell.y >= 0 && cell.y < 2);
            assertTrue(occupied.add(cell));
        }
    }

    @Test
    public void playerUsesKeysAndBotsMoveWithoutInput() {
        LevelLayout layout = new LevelLayout(8, 8, new GridPoint2(0, 0), Collections.emptyList());
        TankSimulation game = new TankSimulation(layout, 1, 0.4f, keyboard, new Random(2));
        Tank player = game.getPlayer();
        Tank bot = game.getTanks().get(1);
        GridPoint2 before = bot.getPosition();
        game.handleControls();
        game.update(0.4f);
        assertEquals(new GridPoint2(0, 0), player.getPosition());
        assertNotEquals(before, bot.getPosition());

        held.add(Keys.RIGHT);
        game.handleControls();
        game.update(0.4f);
        assertEquals(new GridPoint2(1, 0), player.getPosition());
    }

    @Test
    public void playerAndBotThatTargetTheSameCellCannotOverlap() {
        LevelLayout layout = new LevelLayout(3, 1, new GridPoint2(0, 0), Collections.emptyList());
        Random chooseFirst = new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
        TankSimulation game = new TankSimulation(layout, 1, 0.4f, keyboard, chooseFirst);
        Tank bot = game.getTanks().get(1);
        assertEquals(new GridPoint2(2, 0), bot.getPosition());

        held.add(Keys.RIGHT);
        game.handleControls();
        assertEquals(new GridPoint2(1, 0), game.getPlayer().getDestination());
        assertFalse(bot.isMoving());
        assertEquals(new GridPoint2(2, 0), bot.getDestination());
    }

    @Test
    public void crowdedSimulationStaysCollisionFreeAcrossFrames() {
        GridPoint2 tree = new GridPoint2(1, 1);
        LevelLayout layout = new LevelLayout(5, 4, new GridPoint2(0, 0),
                Collections.singletonList(tree));
        TankSimulation game = new TankSimulation(layout, 7, 0.4f, keyboard, new Random(4));
        held.add(Keys.W);
        for (int frame = 0; frame < 300; frame++) {
            game.handleControls();
            Set<GridPoint2> taken = new HashSet<>();
            taken.add(tree);
            for (Tank tank : game.getTanks()) {
                assertTrue(taken.add(tank.getPosition()));
                GridPoint2 next = tank.getDestination();
                assertTrue(next.x >= 0 && next.x < 5 && next.y >= 0 && next.y < 4);
                if (tank.isMoving()) {
                    assertTrue(taken.add(next));
                }
            }
            game.update(0.1f);
        }
    }

    @Test
    public void oneCellLevelHasOnlyThePlayer() {
        LevelLayout layout = new LevelLayout(1, 1, new GridPoint2(0, 0), Collections.emptyList());
        TankSimulation game = new TankSimulation(layout, 3, 0.4f, keyboard, new Random(7));
        assertEquals(Collections.singletonList(game.getPlayer()), game.getTanks());
        assertThrows(IllegalArgumentException.class,
                () -> new TankSimulation(layout, -1, 0.4f, keyboard, new Random(7)));
    }
}
