package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

/** Infrastructure. Адаптер {@link PlayerInput}, переводит клавиши LibGDX в действия игрока. */
public final class KeyboardHandler implements PlayerInput {
    private final IntPredicate held;
    private final IntPredicate justPressed;
    private final List<Runnable> bindings = new ArrayList<>();

    public KeyboardHandler(IntPredicate held, IntPredicate justPressed) {
        this.held = held;
        this.justPressed = justPressed;
    }

    @Override
    public void bindMovement(Consumer<Direction> move) {
        onHeld(() -> move.accept(Direction.UP), Keys.UP, Keys.W);
        onHeld(() -> move.accept(Direction.LEFT), Keys.LEFT, Keys.A);
        onHeld(() -> move.accept(Direction.DOWN), Keys.DOWN, Keys.S);
        onHeld(() -> move.accept(Direction.RIGHT), Keys.RIGHT, Keys.D);
    }

    @Override
    public void bindShot(Runnable shoot) {
        onPress(shoot, Keys.SPACE);
    }

    public void onHeld(Runnable action, int... keys) {
        bind(held, action, keys);
    }

    public void onPress(Runnable action, int... keys) {
        bind(justPressed, action, keys);
    }

    private void bind(IntPredicate keyState, Runnable action, int[] keys) {
        int[] aliases = keys.clone();
        bindings.add(() -> {
            for (int key : aliases) {
                if (keyState.test(key)) {
                    action.run();
                    return;
                }
            }
        });
    }

    @Override
    public void poll() {
        for (Runnable binding : bindings) {
            binding.run();
        }
    }
}
