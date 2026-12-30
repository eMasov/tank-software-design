package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import ru.mipt.bit.platformer.util.TileMovement;

import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.continueProgress;
import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

public final class Tank implements Disposable {
    private static final float STEP_DURATION_SECONDS = 0.4f;

    private final Texture texture;
    private final TextureRegion graphics;
    private final Rectangle rectangle;
    private final GridPoint2 position;
    private final GridPoint2 destination;
    private Direction facing = Direction.RIGHT;
    private float movementProgress = 1f;

    public Tank(int x, int y) {
        texture = new Texture("images/tank_blue.png");
        graphics = new TextureRegion(texture);
        rectangle = createBoundingRectangle(graphics);
        position = new GridPoint2(x, y);
        destination = new GridPoint2(position);
    }

    public void tryMove(Direction direction, GameField field) {
        if (!isEqual(movementProgress, 1f)) {
            return;
        }

        // Turn even if the next cell is occupied.
        facing = direction;
        GridPoint2 next = direction.nextCell(position);
        if (!field.isFree(next)) {
            return;
        }

        destination.set(next);
        movementProgress = 0f;
    }

    public void update(float deltaTime, TileMovement tileMovement) {
        tileMovement.moveRectangleBetweenTileCenters(
                rectangle, position, destination, movementProgress
        );
        movementProgress = continueProgress(movementProgress, deltaTime, STEP_DURATION_SECONDS);
        if (isEqual(movementProgress, 1f)) {
            position.set(destination);
        }
    }

    public void draw(Batch batch) {
        drawTextureRegionUnscaled(batch, graphics, rectangle, facing.getAngle());
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
