package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Disposable;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

public final class GameFieldView implements Disposable {
    private final TiledMap level;
    private final MapRenderer renderer;
    private final TileMovement tileMovement;
    private final TreeView treeView;

    public GameFieldView(GameField field, Batch batch) {
        level = new TmxMapLoader().load("level.tmx");
        renderer = createSingleLayerMapRenderer(level, batch);
        TiledMapTileLayer ground = getSingleLayer(level);
        tileMovement = new TileMovement(ground, Interpolation.smooth);
        treeView = new TreeView(field.getTree(), ground);
    }

    public TileMovement getTileMovement() {
        return tileMovement;
    }

    public void drawGround() {
        renderer.render();
    }

    public void drawObstacles(Batch batch) {
        treeView.draw(batch);
    }

    @Override
    public void dispose() {
        treeView.dispose();
        level.dispose();
    }
}
