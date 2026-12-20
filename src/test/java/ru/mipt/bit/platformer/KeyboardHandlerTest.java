package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class KeyboardHandlerTest {
    private final Set<Integer> held = new HashSet<>();
    private final Set<Integer> pressed = new HashSet<>();
    private final KeyboardHandler keyboard = new KeyboardHandler(held::contains, pressed::contains);

    @Test
    public void aliasesTriggerOnceAndKeepDirectionPriority() {
        List<Direction> moves = new ArrayList<>();
        keyboard.bindMovement(moves::add);
        held.addAll(Arrays.asList(Keys.UP, Keys.W, Keys.A, Keys.DOWN, Keys.D));
        keyboard.poll();
        assertEquals(Arrays.asList(Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT), moves);

        moves.clear();
        held.clear();
        keyboard.poll();
        assertEquals(0, moves.size());
    }

    @Test
    public void heldMovementRepeatsButSpacePressFiresOnce() {
        List<String> actions = new ArrayList<>();
        keyboard.onHeld(() -> actions.add("move"), Keys.W);
        keyboard.onPress(() -> actions.add("space"), Keys.SPACE);
        held.addAll(Arrays.asList(Keys.W, Keys.SPACE));
        pressed.add(Keys.SPACE);

        keyboard.poll();
        pressed.clear();
        keyboard.poll();
        assertEquals(Arrays.asList("move", "space", "move"), actions);
    }
}
