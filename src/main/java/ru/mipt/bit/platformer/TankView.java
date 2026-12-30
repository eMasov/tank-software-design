package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

/** Infrastructure. Базовая отрисовка танка в графическом адаптере LibGDX. */
public final class TankView implements TankRenderer {
    private final Texture texture = new Texture("images/tank_blue.png");
    private final TextureRegion image = new TextureRegion(texture);
    private final Rectangle bounds = createBoundingRectangle(image);

    @Override
    public void draw(Batch batch, Tank tank, float centerX, float centerY) {
        bounds.setCenter(centerX, centerY);
        drawTextureRegionUnscaled(batch, image, bounds, tank.getFacing().getAngle());
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
