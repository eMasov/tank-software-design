package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

/** Domain. Общее правило занятости клеток для объектов поля. Внутренний контракт модели. */
@FunctionalInterface
public interface Obstacle {
    boolean occupies(GridPoint2 cell);
}