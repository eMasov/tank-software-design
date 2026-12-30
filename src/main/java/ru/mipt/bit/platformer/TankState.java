package ru.mipt.bit.platformer;

/**
 * Domain. Поведение танка в текущем состоянии. Другие состояния, например
 * временное ускорение, могут реализовать этот же контракт.
 */
interface TankState {
    float stepDuration(float normalDuration);

    default boolean canShoot() {
        return true;
    }
}
