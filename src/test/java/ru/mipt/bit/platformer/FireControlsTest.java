package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class FireControlsTest {
    @Test
    public void oneSpacePressEnqueuesOneShotEvenIfHeld() {
        Set<Integer> pressed = new HashSet<>();
        pressed.add(Keys.SPACE);
        KeyboardHandler keyboard = new KeyboardHandler(key -> key == Keys.SPACE, pressed::contains);
        LevelLayout layout = new LevelLayout(8, 1, new GridPoint2(0, 0), Collections.emptyList());
        TankSimulation game = new TankSimulation(layout, 0, 0.4f, keyboard, new Random(2));

        game.collectCommands();
        assertTrue(game.getField().getBullets().isEmpty());
        game.executeCommands();
        assertEquals(1, game.getField().getBullets().size());
        pressed.clear();
        game.handleControls();
        assertEquals(1, game.getField().getBullets().size());
        game.update(Bullet.STEP_SECONDS);
        assertEquals(new GridPoint2(2, 0), game.getField().getBullets().get(0).getPosition());
    }

    @Test
    public void aiCanShootInsteadOfMovingAndWaitsForNextDecision() {
        List<String> actions = new ArrayList<>();
        Random chooseShot = new Random() {
            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        };
        RandomTankController bot = new RandomTankController(new Tank(0, 0, 0.4f),
                cell -> true, chooseShot, direction -> actions.add("move"), () -> actions.add("shoot"));
        bot.poll();
        bot.update(0.1f);
        bot.poll();
        assertEquals(Collections.singletonList("shoot"), actions);
        bot.update(0.4f);
        bot.poll();
        assertEquals(2, actions.size());
    }

    @Test
    public void deadPlayerCannotShootOrMove() {
        LevelLayout layout = new LevelLayout(2, 1, new GridPoint2(1, 0), Collections.emptyList());
        KeyboardHandler input = new KeyboardHandler(key -> key == Keys.LEFT, key -> key == Keys.SPACE);
        TankSimulation game = new TankSimulation(layout, 1, 0.4f, input, new Random(4));
        Tank bot = game.getTanks().get(1);
        bot.shoot(101, game.getField()::addBullet);
        assertTrue(game.getPlayer().isDestroyed());
        game.handleControls();
        game.update(0.1f);
        assertEquals(Collections.singletonList(bot), game.getTanks());
        assertFalse(game.getPlayer().isMoving());
        assertEquals(100, bot.getHealth());
    }
}
