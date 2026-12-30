package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.Disposable;

/** Infrastructure. Внутренний интерфейс графического адаптера для рисования танка и декораторов. */
interface TankRenderer extends Disposable {
    void draw(Batch batch, Tank tank, float centerX, float centerY);
}
