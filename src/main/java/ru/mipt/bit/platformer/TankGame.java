package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

public final class TankGame extends ApplicationAdapter {
    private Tank tank;
    private KeyboardHandler input;
    private Batch batch;
    private TankView tankView;
    private GameFieldView fieldView;

    @Override
    public void create() {
        GameField field = new GameField(new Tree(1, 3));
        tank = new Tank(1, 1);
        input = new KeyboardHandler(Gdx.input::isKeyPressed, Gdx.input::isKeyJustPressed);
        input.bindMovement(direction -> tank.tryMove(direction, field));

        batch = new SpriteBatch();
        fieldView = new GameFieldView(field, batch);
        tankView = new TankView(fieldView.getTileMovement());
    }

    @Override
    public void render() {
        input.poll();
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
        fieldView.drawGround();
        batch.begin();
        tankView.draw(batch, tank);
        fieldView.drawObstacles(batch);
        batch.end();
        tank.update(Gdx.graphics.getDeltaTime());
    }

    @Override
    public void dispose() {
        tankView.dispose();
        fieldView.dispose();
        batch.dispose();
    }
}
