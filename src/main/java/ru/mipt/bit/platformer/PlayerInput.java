package ru.mipt.bit.platformer;

import java.util.function.Consumer;

/**
 * Application. Выходной порт опроса управления. Симуляция задаёт действия,
 * а адаптер решает, какие физические кнопки им соответствуют.
 */
public interface PlayerInput extends TankController {
    void bindMovement(Consumer<Direction> move);
    void bindShot(Runnable shoot);
}
