package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

/** Application. Данные уровня, которые возвращает порт {@link LevelSource} для создания партии. */
public final class LevelLayout {
    private final int width;
    private final int height;
    private final GridPoint2 playerStart;
    private final List<GridPoint2> treePositions;

    public LevelLayout(int width, int height, GridPoint2 playerStart,
                       List<GridPoint2> treePositions) {
        this.width = width;
        this.height = height;
        this.playerStart = new GridPoint2(playerStart);
        this.treePositions = copyPositions(treePositions);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public GridPoint2 getPlayerStart() {
        return new GridPoint2(playerStart);
    }

    public List<GridPoint2> getTreePositions() {
        return copyPositions(treePositions);
    }

    private static List<GridPoint2> copyPositions(List<GridPoint2> positions) {
        List<GridPoint2> copy = new ArrayList<>(positions.size());
        for (GridPoint2 position : positions) {
            copy.add(new GridPoint2(position));
        }
        return copy;
    }
}
