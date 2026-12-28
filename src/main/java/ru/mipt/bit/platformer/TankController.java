package ru.mipt.bit.platformer;

@FunctionalInterface
public interface TankController {
    void poll();

    default void update(float seconds) {
    }
}
