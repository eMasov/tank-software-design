package ru.mipt.bit.platformer;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import java.util.Random;

/** Infrastructure. Точка сборки приложения, выбирает источник уровня и запускает окно LWJGL. */
public class GameDesktopLauncher {
    public static void main(String[] args) {
        LevelSource source = selectLevel(args);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new TankGame(source), config);
    }

    static LevelSource selectLevel(String[] args) {
        if (args.length == 0 || (args.length == 1 && "file".equals(args[0]))) {
            return new FileLevelSource("/levels/level1.txt");
        }
        if (args.length == 1 && "random".equals(args[0])) {
            return new RandomLevelSource(10, 8, 12, new Random());
        }
        throw new IllegalArgumentException("Choose level mode: file or random");
    }
}
