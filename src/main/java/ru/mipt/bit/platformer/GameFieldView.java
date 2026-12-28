package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Disposable;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

public final class GameFieldView implements FieldListener, Disposable {
    private final TiledMap level;
    private final MapRenderer renderer;
    private final TiledMapTileLayer ground;
    private final GameField field;
    private final Tank player;
    private final TankView tankView;
    private final BulletView bulletView;
    private final Map<Obstacle, ObstacleView> obstacleViews = new LinkedHashMap<>();
    private final Set<Tank> tanks = new LinkedHashSet<>();
    private final Set<Bullet> bullets = new LinkedHashSet<>();

    public GameFieldView(Batch batch, TankSimulation simulation, LevelLayout layout) {
        level = new TmxMapLoader().load("level.tmx");
        ground = getSingleLayer(level);
        if (layout.getWidth() > ground.getWidth() || layout.getHeight() > ground.getHeight()) {
            level.dispose();
            throw new IllegalArgumentException("Level layout exceeds the background map");
        }
        renderer = createSingleLayerMapRenderer(level, batch);
        tankView = new TankView(new TileMovement(ground, Interpolation.smooth));
        bulletView = new BulletView(ground);
        player = simulation.getPlayer();
        field = simulation.getField();
        field.subscribe(this);
    }

    @Override
    public void obstacleAdded(Obstacle obstacle) {
        if (obstacle instanceof Tank) {
            tanks.add((Tank) obstacle);
        } else if (obstacle instanceof Tree) {
            obstacleViews.put(obstacle, new TreeView((Tree) obstacle, ground));
        }
    }

    @Override
    public void obstacleRemoved(Obstacle obstacle) {
        tanks.remove(obstacle);
        ObstacleView view = obstacleViews.remove(obstacle);
        if (view != null) {
            view.dispose();
        }
    }

    @Override
    public void bulletAdded(Bullet bullet) {
        bullets.add(bullet);
    }

    @Override
    public void bulletRemoved(Bullet bullet) {
        bullets.remove(bullet);
    }

    public void draw(Batch batch) {
        renderer.render();
        batch.begin();
        for (Tank tank : tanks) {
            if (tank != player) {
                batch.setColor(0.55f, 0.55f, 0.55f, 1f);
            }
            tankView.draw(batch, tank);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        for (ObstacleView view : obstacleViews.values()) {
            view.draw(batch);
        }
        for (Bullet bullet : bullets) {
            bulletView.draw(batch, bullet);
        }
        batch.end();
    }

    @Override
    public void dispose() {
        field.unsubscribe(this);
        obstacleViews.values().forEach(ObstacleView::dispose);
        tankView.dispose();
        bulletView.dispose();
        level.dispose();
    }
}
