package ru.mipt.bit.platformer;

public final class ToggleHealthBarsCommand implements Runnable {
    private boolean visible;

    @Override
    public void run() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }
}
