package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Disposable;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.ArrayList;
import java.util.List;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

public final class GameFieldView implements Disposable {
    private final TiledMap level;
    private final MapRenderer renderer;
    private final TiledMapTileLayer ground;
    private final TileMovement tileMovement;
    private final List<ObstacleView> obstacleViews = new ArrayList<>();

    public GameFieldView(Batch batch) {
        level = new TmxMapLoader().load("level.tmx");
        renderer = createSingleLayerMapRenderer(level, batch);
        ground = getSingleLayer(level);
        tileMovement = new TileMovement(ground, Interpolation.smooth);
    }

    public TiledMapTileLayer getGroundLayer() {
        return ground;
    }

    public TileMovement getTileMovement() {
        return tileMovement;
    }

    public void addObstacleView(ObstacleView view) {
        obstacleViews.add(view);
    }

    public void drawGround() {
        renderer.render();
    }

    public void drawObstacles(Batch batch) {
        for (ObstacleView view : obstacleViews) {
            view.draw(batch);
        }
    }

    @Override
    public void dispose() {
        for (ObstacleView view : obstacleViews) {
            view.dispose();
        }
        level.dispose();
    }
}