package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

public final class TankView implements Disposable {
    private final Texture texture = new Texture("images/tank_blue.png");
    private final TextureRegion image = new TextureRegion(texture);
    private final Rectangle bounds = createBoundingRectangle(image);
    private final TileMovement movement;

    public TankView(TileMovement movement) {
        this.movement = movement;
    }

    public void draw(Batch batch, Tank tank) {
        movement.moveRectangleBetweenTileCenters(
                bounds, tank.getPosition(), tank.getDestination(), tank.getMovementProgress());
        drawTextureRegionUnscaled(batch, image, bounds, tank.getFacing().getAngle());
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
