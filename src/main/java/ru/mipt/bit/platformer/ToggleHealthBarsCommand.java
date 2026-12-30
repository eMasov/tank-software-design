package ru.mipt.bit.platformer;

/** Application. Команда переключения видимости полосок, не зависит от клавиш и способа отрисовки. */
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
