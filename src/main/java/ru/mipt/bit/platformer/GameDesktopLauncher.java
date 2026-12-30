package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

public class GameDesktopLauncher extends ApplicationAdapter {
    private Batch batch;
    private GameField field;
    private Tank tank;

    @Override
    public void create() {
        batch = new SpriteBatch();
        field = new GameField(batch);
        tank = new Tank(1, 1);
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        handleMovement(Direction.UP, Keys.UP, Keys.W);
        handleMovement(Direction.LEFT, Keys.LEFT, Keys.A);
        handleMovement(Direction.DOWN, Keys.DOWN, Keys.S);
        handleMovement(Direction.RIGHT, Keys.RIGHT, Keys.D);
        tank.update(Gdx.graphics.getDeltaTime(), field.getTileMovement());

        field.drawGround();
        batch.begin();
        tank.draw(batch);
        field.drawObstacles(batch);
        batch.end();
    }

    private void handleMovement(Direction direction, int arrowKey, int letterKey) {
        if (Gdx.input.isKeyPressed(arrowKey) || Gdx.input.isKeyPressed(letterKey)) {
            tank.tryMove(direction, field);
        }
    }

    @Override
    public void dispose() {
        tank.dispose();
        field.dispose();
        batch.dispose();
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}
