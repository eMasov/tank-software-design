package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;
import static ru.mipt.bit.platformer.util.GdxGameUtils.moveRectangleAtTileCenter;

/** Infrastructure. Часть графического адаптера, рисует дерево в клетке поля. */
public final class TreeView implements ObstacleView {
    private final Texture texture;
    private final TextureRegion image;
    private final Rectangle bounds;

    public TreeView(Tree tree, TiledMapTileLayer ground) {
        texture = new Texture("images/greenTree.png");
        image = new TextureRegion(texture);
        bounds = createBoundingRectangle(image);
        moveRectangleAtTileCenter(ground, bounds, tree.getPosition());
    }

    @Override
    public void draw(Batch batch) {
        drawTextureRegionUnscaled(batch, image, bounds, 0f);
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}