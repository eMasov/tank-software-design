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
        Tree tree = new Tree(1, 3);
        GameField field = new GameField(tree);
        tank = new Tank(1, 1, 0.4f);

        input = new KeyboardHandler(
                Gdx.input::isKeyPressed,
                Gdx.input::isKeyJustPressed
        );
        input.bindMovement(direction -> tank.tryMove(direction, field::isFree));

        batch = new SpriteBatch();
        fieldView = new GameFieldView(batch);
        fieldView.addObstacleView(new TreeView(tree, fieldView.getGroundLayer()));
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