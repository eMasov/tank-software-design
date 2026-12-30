package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.Collections;
import java.util.Random;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class GameSessionTest {
    private static final class TestInput implements PlayerInput {
        private Consumer<Direction> move;
        private Runnable shoot;

        @Override public void bindMovement(Consumer<Direction> move) { this.move = move; }
        @Override public void bindShot(Runnable shoot) { this.shoot = shoot; }

        @Override
        public void poll() {
            move.accept(Direction.UP);
            shoot.run();
        }
    }

    @Test
    public void frameCollectsActionsExecutesThemAndAdvancesTimeWithoutKeyboard() {
        LevelLayout layout = new LevelLayout(1, 5, new GridPoint2(0, 0), Collections.emptyList());
        TankSimulation simulation = new TankSimulation(layout, 0, 1f, new TestInput(), new Random(1));
        GameSession session = simulation;
        ToggleHealthBarsCommand toggle = new ToggleHealthBarsCommand();
        session.enqueue(toggle);
        assertFalse(toggle.isVisible());
        session.tick(Bullet.STEP_SECONDS);
        assertTrue(toggle.isVisible());
        assertEquals(Bullet.STEP_SECONDS, simulation.getPlayer().getMovementProgress(), 0f);
        assertEquals(new GridPoint2(0, 2), simulation.getField().getBullets().get(0).getPosition());
    }
}
