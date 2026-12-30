package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.utils.Disposable;

/** Infrastructure. Часть графического адаптера, рисует снаряд средствами LibGDX. */
final class BulletView implements Disposable {
    private static final int SIZE = 24;
    private final Texture texture;
    private final TiledMapTileLayer ground;

    BulletView(TiledMapTileLayer ground) {
        this.ground = ground;
        Pixmap image = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        try {
            image.setColor(0x482510ff);
            image.fillCircle(12, 12, 11);
            image.setColor(0xff9d16ff);
            image.fillCircle(12, 12, 8);
            image.setColor(0xfff9aaff);
            image.fillCircle(11, 11, 5);
            texture = new Texture(image);
        } finally {
            image.dispose();
        }
    }

    void draw(Batch batch, Bullet bullet) {
        GridPoint2 cell = bullet.getPosition();
        float x = (cell.x + 0.5f) * ground.getTileWidth();
        float y = (cell.y + 0.5f) * ground.getTileHeight();
        batch.draw(texture, x - SIZE / 2f, y - SIZE / 2f);
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
