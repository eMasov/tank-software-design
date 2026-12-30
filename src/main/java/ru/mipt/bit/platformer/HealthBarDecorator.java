package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

import java.util.function.BooleanSupplier;

/** Infrastructure. Декоратор графического адаптера, добавляет полоску здоровья к изображению танка. */
final class HealthBarDecorator implements TankRenderer {
    private static final int WIDTH = 76;
    private static final int HEIGHT = 8;
    private static final int OFFSET_Y = 49;
    private final TankRenderer wrapped;
    private final Texture pixel;
    private final BooleanSupplier visible;

    HealthBarDecorator(TankRenderer wrapped, BooleanSupplier visible) {
        this.visible = visible;
        this.wrapped = wrapped;
        Pixmap image = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        try {
            image.setColor(0xffffffff);
            image.fill();
            pixel = new Texture(image);
        } finally {
            image.dispose();
        }
    }

    @Override
    public void draw(Batch batch, Tank tank, float centerX, float centerY) {
        wrapped.draw(batch, tank, centerX, centerY);

        if (!visible.getAsBoolean()) {
            return;
        }

        float x = Math.round(centerX) - WIDTH / 2f;
        float y = Math.round(centerY) + OFFSET_Y;
        float fraction = tank.getHealthFraction();
        float previousColor = batch.getPackedColor();

        batch.setColor(0.08f, 0.11f, 0.13f, 1f);
        batch.draw(pixel, x - 2, y - 2, WIDTH + 4, HEIGHT + 4);
        batch.setColor(0.48f, 0.16f, 0.15f, 1f);
        batch.draw(pixel, x, y, WIDTH, HEIGHT);
        if (fraction > 0f) {
            batch.setColor(0.31f, 0.94f, 0.45f, 1f);
            batch.draw(pixel, x, y, WIDTH * fraction, HEIGHT);
        }
        batch.setPackedColor(previousColor);
    }

    @Override
    public void dispose() {
        pixel.dispose();
        wrapped.dispose();
    }
}
