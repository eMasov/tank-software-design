package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

/** Infrastructure. Адаптер выходного порта {@link FieldListener}, синхронизирует графику с моделью. */
public final class GameFieldView implements FieldListener, Disposable {
    private final TiledMap level;
    private final MapRenderer renderer;
    private final FitViewport viewport;
    private final TiledMapTileLayer ground;
    private final GameField field;
    private final Tank player;
    private final TankRenderer tankView;
    private final TileMovement movement;
    private final Rectangle tankCenter = new Rectangle();
    private final BulletView bulletView;
    private final Map<Obstacle, ObstacleView> obstacleViews = new LinkedHashMap<>();
    private final Set<Tank> tanks = new LinkedHashSet<>();
    private final Set<Bullet> bullets = new LinkedHashSet<>();

    public GameFieldView(Batch batch, TankSimulation simulation, LevelLayout layout,
                         BooleanSupplier showHealthBars) {
        level = new TmxMapLoader().load("level.tmx");
        ground = getSingleLayer(level);
        if (layout.getWidth() > ground.getWidth() || layout.getHeight() > ground.getHeight()) {
            level.dispose();
            throw new IllegalArgumentException("Level layout exceeds the background map");
        }
        renderer = createSingleLayerMapRenderer(level, batch);
        viewport = new FitViewport(ground.getWidth() * ground.getTileWidth(),
                ground.getHeight() * ground.getTileHeight());
        movement = new TileMovement(ground, Interpolation.smooth);
        tankView = new HealthBarDecorator(new TankView(), showHealthBars);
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

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void draw(Batch batch) {
        batch.setProjectionMatrix(viewport.getCamera().combined);
        renderer.render();
        batch.begin();
        for (Tank tank : tanks) {
            if (tank != player) {
                batch.setColor(0.55f, 0.55f, 0.55f, 1f);
            }
            // A zero-size rectangle gives the interpolated center for both sprite and bar.
            movement.moveRectangleBetweenTileCenters(tankCenter, tank.getPosition(),
                    tank.getDestination(), tank.getMovementProgress());
            tankView.draw(batch, tank, tankCenter.x, tankCenter.y);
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
