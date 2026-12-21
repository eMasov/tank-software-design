package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FileLevelSourceTest {
    private LevelLayout parse(String text) throws IOException {
        return FileLevelSource.parse(new BufferedReader(new StringReader(text)));
    }

    @Test
    public void readsTopRowFirstAndSupportsWindowsLineEndings() throws IOException {
        LevelLayout layout = parse("T__\r\n_XT\r\n");
        assertEquals(3, layout.getWidth());
        assertEquals(2, layout.getHeight());
        assertEquals(new GridPoint2(1, 0), layout.getPlayerStart());
        assertEquals(Arrays.asList(new GridPoint2(0, 1), new GridPoint2(2, 0)),
                layout.getTreePositions());
    }

    @Test
    public void rejectsMalformedLevels() {
        for (String invalid : Arrays.asList("", "X_\n_", "__", "XX", "X?")) {
            assertThrows(IllegalArgumentException.class, () -> parse(invalid));
        }
    }

    @Test
    public void errorIdentifiesInvalidCell() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> parse("_X\n_?"));
        assertTrue(error.getMessage().contains("row 2, column 2"));
    }

    @Test
    public void loadsPackagedLevelByDefault() {
        LevelLayout layout = GameDesktopLauncher.selectLevel(new String[0]).load();
        assertEquals(10, layout.getWidth());
        assertEquals(8, layout.getHeight());
        assertEquals(new GridPoint2(5, 1), layout.getPlayerStart());
        assertEquals(15, layout.getTreePositions().size());
    }

    @Test
    public void reportsMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> new FileLevelSource("/levels/missing.txt").load());
    }
}
