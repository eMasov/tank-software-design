package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

public final class TankGame extends ApplicationAdapter {
    private final LevelSource source;
    private Tank tank;
    private KeyboardHandler input;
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

        List<Tree> trees = new ArrayList<>();
        for (GridPoint2 cell : layout.getTreePositions()) {
            Tree tree = new Tree(cell.x, cell.y);
            trees.add(tree);
            fieldView.addObstacleView(new TreeView(tree, fieldView.getGroundLayer()));
        }
        GameField field = new GameField(trees.toArray(new Obstacle[0]));
        GridPoint2 start = layout.getPlayerStart();
        tank = new Tank(start.x, start.y, 0.4f);
        tankView = new TankView(fieldView.getTileMovement());

        input = new KeyboardHandler(Gdx.input::isKeyPressed, Gdx.input::isKeyJustPressed);
        input.bindMovement(direction -> tank.tryMove(direction, field::isFree));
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
