package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Random;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

public final class TankGame extends ApplicationAdapter {
    private static final int BOT_COUNT = 3;
    private final LevelSource source;
    private TankSimulation simulation;
    private Batch batch;
    private TankView tankView;
    private GameFieldView fieldView;

    public TankGame(LevelSource source) {
        this.source = source;
    }

    @Override
    public void create() {
        LevelLayout layout = source.load();
        batch = new SpriteBatch();
        fieldView = new GameFieldView(batch);
        if (layout.getWidth() > fieldView.getGroundLayer().getWidth()
                || layout.getHeight() > fieldView.getGroundLayer().getHeight()) {
            fieldView.dispose();
            batch.dispose();
            throw new IllegalArgumentException("Level layout exceeds the background map");
        }
        KeyboardHandler keyboard = new KeyboardHandler(
                Gdx.input::isKeyPressed, Gdx.input::isKeyJustPressed);
        simulation = new TankSimulation(layout, BOT_COUNT, 0.4f, keyboard, new Random());
        for (Tree tree : simulation.getTrees()) {
            fieldView.addObstacleView(new TreeView(tree, fieldView.getGroundLayer()));
        }
        tankView = new TankView(fieldView.getTileMovement());
    }

    @Override
    public void render() {
        simulation.handleControls();

        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
        fieldView.drawGround();

        batch.begin();
        for (Tank tank : simulation.getTanks()) {
            if (tank != simulation.getPlayer()) {
                batch.setColor(0.55f, 0.55f, 0.55f, 1f);
            }
            tankView.draw(batch, tank);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        fieldView.drawObstacles(batch);
        batch.end();

        simulation.update(Gdx.graphics.getDeltaTime());
    }

    @Override
    public void dispose() {
        tankView.dispose();
        fieldView.dispose();
        batch.dispose();
    }
}
