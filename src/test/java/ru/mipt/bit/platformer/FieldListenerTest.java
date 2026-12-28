package ru.mipt.bit.platformer;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class FieldListenerTest {
    private static class Recorder implements FieldListener {
        final List<Object> added = new ArrayList<>();
        final List<Object> removed = new ArrayList<>();

        @Override public void obstacleAdded(Obstacle obstacle) { added.add(obstacle); }
        @Override public void obstacleRemoved(Obstacle obstacle) { removed.add(obstacle); }
        @Override public void bulletAdded(Bullet bullet) { added.add(bullet); }
        @Override public void bulletRemoved(Bullet bullet) { removed.add(bullet); }
    }

    @Test
    public void snapshotAndGameEventsUseTheSameSubscription() {
        Tree tree = new Tree(5, 0);
        Tank player = new Tank(0, 0, 0.4f);
        Tank target = new Tank(3, 0, 0.4f, 0);
        GameField field = new GameField(6, 1, tree, player, target);
        Recorder first = new Recorder();
        field.subscribe(first);
        field.subscribe(first);
        assertEquals(Arrays.asList(tree, player, target), first.added);

        player.shoot(1, field::addBullet);
        Bullet bullet = field.getBullets().get(0);
        assertSame(bullet, first.added.get(3));
        Recorder late = new Recorder();
        field.subscribe(late);
        assertEquals(first.added, late.added);

        field.unsubscribe(first);
        field.update(1f);
        assertTrue(first.removed.isEmpty());
        assertEquals(Arrays.asList(bullet, target), late.removed);
        Recorder last = new Recorder();
        field.subscribe(last);
        assertEquals(Arrays.asList(tree, player), last.added);
    }

    @Test
    public void immediateTreeContactLeavesNoVisibleBullet() {
        Tank player = new Tank(0, 0, 0.4f);
        GameField field = new GameField(2, 1, player, new Tree(1, 0));
        Recorder recorder = new Recorder();
        field.subscribe(recorder);
        player.shoot(1, field::addBullet);
        assertSame(recorder.added.get(2), recorder.removed.get(0));
        assertTrue(field.getBullets().isEmpty());
    }
}
