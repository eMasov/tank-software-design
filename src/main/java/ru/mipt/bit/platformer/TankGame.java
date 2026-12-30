package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Random;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

/** Infrastructure. Входной адаптер LibGDX связывает игровой цикл с портом {@link GameSession}. */
public final class TankGame extends ApplicationAdapter {
    private static final int BOT_COUNT = 3;
    private final LevelSource source;
    private GameSession session;
    private Batch batch;
    private GameFieldView fieldView;

    public TankGame(LevelSource source) {
        this.source = source;
    }

    @Override
    public void create() {
        LevelLayout layout = source.load();
        KeyboardHandler keyboard = new KeyboardHandler(
                Gdx.input::isKeyPressed, Gdx.input::isKeyJustPressed);
        TankSimulation simulation = new TankSimulation(layout, BOT_COUNT, 0.4f, keyboard, new Random());
        session = simulation;
        ToggleHealthBarsCommand healthBars = new ToggleHealthBarsCommand();
        keyboard.onPress(() -> session.enqueue(healthBars), Keys.L);
        batch = new SpriteBatch();
        try {
            fieldView = new GameFieldView(batch, simulation, layout, healthBars::isVisible);
        } catch (RuntimeException error) {
            batch.dispose();
            throw error;
        }
    }

    @Override
    public void resize(int width, int height) {
        fieldView.resize(width, height);
    }

    @Override
    public void render() {
        session.tick(Gdx.graphics.getDeltaTime());

        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
        fieldView.draw(batch);
    }

    @Override
    public void dispose() {
        fieldView.dispose();
        batch.dispose();
    }
}
