package ru.mipt.bit.platformer;

/** Application. Выходной порт получения начальной карты без привязки к формату хранения. */
public interface LevelSource {
    LevelLayout load();
}
