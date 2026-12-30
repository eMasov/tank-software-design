package ru.mipt.bit.platformer;

/**
 * Application. Входной порт игрового цикла. Адаптер окна передаёт команды
 * и прошедшее время, а порядок обработки кадра определяет симуляция.
 */
public interface GameSession {
    void enqueue(Runnable command);
    void tick(float seconds);
}
