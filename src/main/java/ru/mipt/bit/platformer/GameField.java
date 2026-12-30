package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Domain. Управляет объектами, занятостью клеток, столкновениями и событиями поля. */
public final class GameField {
    private final int width;
    private final int height;
    private final List<Obstacle> obstacles;
    private final List<Bullet> bullets = new ArrayList<>();
    private final Set<FieldListener> listeners = new LinkedHashSet<>();

    public GameField(int width, int height, Obstacle... obstacles) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Field dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.obstacles = new ArrayList<>(Arrays.asList(obstacles));
    }

    public void subscribe(FieldListener listener) {
        if (listeners.add(listener)) {
            obstacles.forEach(listener::obstacleAdded);
            bullets.forEach(listener::bulletAdded);
        }
    }

    public void unsubscribe(FieldListener listener) {
        listeners.remove(listener);
    }

    private boolean inside(GridPoint2 cell) {
        return cell.x >= 0 && cell.y >= 0 && cell.x < width && cell.y < height;
    }

    public boolean isFree(GridPoint2 cell) {
        if (!inside(cell)) {
            return false;
        }
        for (Obstacle obstacle : obstacles) {
            if (obstacle.occupies(cell)) {
                return false;
            }
        }
        return true;
    }

    public List<Tank> getTanks() {
        List<Tank> tanks = new ArrayList<>();
        for (Obstacle obstacle : obstacles) {
            if (obstacle instanceof Tank) {
                tanks.add((Tank) obstacle);
            }
        }
        return Collections.unmodifiableList(tanks);
    }

    public List<Bullet> getBullets() {
        return Collections.unmodifiableList(bullets);
    }

    public void addBullet(Bullet bullet) {
        if (inside(bullet.getPosition())) {
            bullets.add(bullet);
            listeners.forEach(listener -> listener.bulletAdded(bullet));
            resolveContacts(Collections.emptyMap());
        }
    }

    public void update(float seconds) {
        if (!Float.isFinite(seconds) || seconds < 0f) {
            throw new IllegalArgumentException("Invalid elapsed time");
        }
        // A tank can start moving into a projectile during the command phase.
        resolveContacts(Collections.emptyMap());
        float remaining = seconds;
        while (remaining > 0f) {
            float step = remaining;
            for (Bullet bullet : bullets) {
                step = Math.min(step, bullet.timeToNextCell());
            }
            for (Obstacle obstacle : obstacles) {
                if (obstacle instanceof Tank) {
                    ((Tank) obstacle).update(step);
                }
            }

            Map<Bullet, GridPoint2> previous = new LinkedHashMap<>();
            for (Bullet bullet : bullets) {
                previous.put(bullet, bullet.getPosition());
                bullet.advance(step);
            }
            resolveContacts(previous);
            remaining -= step;
        }
    }

    private void resolveContacts(Map<Bullet, GridPoint2> previous) {
        if (bullets.isEmpty()) {
            return;
        }

        Set<Bullet> spent = new LinkedHashSet<>();
        Set<Tank> destroyed = new LinkedHashSet<>();
        for (int i = 0; i < bullets.size(); i++) {
            Bullet bullet = bullets.get(i);
            GridPoint2 cell = bullet.getPosition();
            if (!inside(cell)) {
                spent.add(bullet);
                continue;
            }

            for (int j = 0; j < i; j++) {
                Bullet other = bullets.get(j);
                GridPoint2 otherCell = other.getPosition();
                boolean crossed = cell.equals(previous.get(other))
                        && otherCell.equals(previous.get(bullet));
                if (cell.equals(otherCell) || crossed) {
                    spent.add(bullet);
                    spent.add(other);
                }
            }

            for (Obstacle obstacle : obstacles) {
                if (bullet.canHit(obstacle)) {
                    spent.add(bullet);
                    if (obstacle instanceof Tank) {
                        Tank target = (Tank) obstacle;
                        target.takeHit(bullet);
                        if (target.isDestroyed()) {
                            destroyed.add(target);
                        }
                    }
                    break;
                }
            }
        }

        // Notify only after the traversal, including simultaneous collisions.
        for (Bullet bullet : spent) {
            bullets.remove(bullet);
            listeners.forEach(listener -> listener.bulletRemoved(bullet));
        }
        for (Tank tank : destroyed) {
            obstacles.remove(tank);
            listeners.forEach(listener -> listener.obstacleRemoved(tank));
        }
    }
}
