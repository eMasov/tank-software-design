package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.Disposable;

/** Infrastructure. Внутренний интерфейс отрисовки препятствий графическим адаптером. */
public interface ObstacleView extends Disposable {
    void draw(Batch batch);
}