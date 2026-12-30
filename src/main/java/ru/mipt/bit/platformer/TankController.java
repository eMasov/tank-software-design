package ru.mipt.bit.platformer;

/** Application. Общий контракт стратегий управления игроком и ботами. */
@FunctionalInterface
public interface TankController {
    void poll();

    default void update(float seconds) {
    }
}
