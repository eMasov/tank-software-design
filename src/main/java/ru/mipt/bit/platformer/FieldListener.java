package ru.mipt.bit.platformer;

public interface FieldListener {
    void obstacleAdded(Obstacle obstacle);
    void obstacleRemoved(Obstacle obstacle);
    void bulletAdded(Bullet bullet);
    void bulletRemoved(Bullet bullet);
}
