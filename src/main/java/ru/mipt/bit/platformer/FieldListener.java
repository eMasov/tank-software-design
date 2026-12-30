package ru.mipt.bit.platformer;

/** Domain. Выходной порт событий поля. Через него модель сообщает о появлении и удалении объектов. */
public interface FieldListener {
    void obstacleAdded(Obstacle obstacle);
    void obstacleRemoved(Obstacle obstacle);
    void bulletAdded(Bullet bullet);
    void bulletRemoved(Bullet bullet);
}
