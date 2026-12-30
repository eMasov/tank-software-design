package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class HealthBarsTest {
    private final Set<Integer> pressed = new HashSet<>();
    private final KeyboardHandler keyboard = new KeyboardHandler(
            key -> key == Keys.L, pressed::contains);
    private final ToggleHealthBarsCommand toggle = new ToggleHealthBarsCommand();

    private TankSimulation gameWithTwoTanks() {
        LevelLayout layout = new LevelLayout(2, 1, new GridPoint2(0, 0), Collections.emptyList());
        TankSimulation game = new TankSimulation(layout, 1, 0.4f, keyboard, new Random(7));
        keyboard.onPress(() -> game.enqueue(toggle), Keys.L);
        return game;
    }

    @Test
    public void pressingLTogglesAtCommandExecutionAndHoldingDoesNotRepeat() {
        TankSimulation game = gameWithTwoTanks();
        assertFalse(toggle.isVisible());
        pressed.add(Keys.L);
        game.collectCommands();
        assertFalse(toggle.isVisible());
        game.executeCommands();
        assertTrue(toggle.isVisible());

        pressed.clear();
        game.handleControls();
        assertTrue(toggle.isVisible());
        pressed.add(Keys.L);
        game.handleControls();
        assertFalse(toggle.isVisible());
    }

    @Test
    public void shortcutStillWorksAfterPlayerDies() {
        TankSimulation game = gameWithTwoTanks();
        Tank bot = game.getTanks().get(1);
        bot.tryMove(Direction.LEFT, game.getField()::isFree);
        bot.shoot(101, game.getField()::addBullet);
        assertTrue(game.getPlayer().isDestroyed());
        game.update(0.1f);

        pressed.add(Keys.L);
        game.handleControls();
        assertTrue(toggle.isVisible());
        assertEquals(Collections.singletonList(bot), game.getTanks());
    }

    @Test
    public void playerAndBotsStartFullAndThirdHitDestroysTheTarget() {
        TankSimulation game = gameWithTwoTanks();
        Tank target = game.getTanks().get(1);
        for (Tank tank : game.getTanks()) {
            assertEquals(100, tank.getHealth());
            assertEquals(1f, tank.getHealthFraction(), 0f);
        }

        game.requestShot(game.getPlayer());
        game.executeCommands();
        assertEquals(50, target.getHealth());
        assertEquals(0.5f, target.getHealthFraction(), 0f);

        game.requestShot(game.getPlayer());
        game.executeCommands();
        assertEquals(0f, target.getHealthFraction(), 0f);
        assertTrue(game.getTanks().contains(target));

        game.requestShot(game.getPlayer());
        game.executeCommands();
        assertFalse(game.getTanks().contains(target));
        assertEquals(0f, target.getHealthFraction(), 0f);
    }

    @Test
    public void fractionUsesEachTanksStartingHealthAndHandlesZero() {
        Tank tank = new Tank(0, 0, 0.4f, 80);
        Tank attacker = new Tank(0, 0, 0.4f);
        attacker.shoot(20, tank::takeHit);
        assertEquals(0.75f, tank.getHealthFraction(), 0f);
        assertEquals(0f, new Tank(0, 0, 0.4f, 0).getHealthFraction(), 0f);
    }
}
