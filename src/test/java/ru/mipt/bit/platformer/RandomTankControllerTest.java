package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class RandomTankControllerTest {
    @Test
    public void picksOnlyAvailableDirectionAndWaitsForCurrentStep() {
        Tank tank = new Tank(1, 1, 1f);
        Predicate<GridPoint2> onlyLeft = cell -> cell.equals(new GridPoint2(0, 1));
        List<Direction> requests = new ArrayList<>();
        RandomTankController ai = new RandomTankController(tank, onlyLeft, new Random(7),
                requests::add);

        ai.poll();
        assertEquals(Collections.singletonList(Direction.LEFT), requests);
        new MoveCommand(tank, requests.get(0), onlyLeft).run();
        tank.update(0.5f);
        ai.poll();
        assertEquals(1, requests.size());
    }

    @Test
    public void trappedBotDoesNotIssueCommands() {
        Tank tank = new Tank(0, 0, 1f);
        List<Direction> requests = new ArrayList<>();
        new RandomTankController(tank, cell -> false, new Random(7), requests::add).poll();
        assertTrue(requests.isEmpty());
    }

    @Test
    public void usesRandomChoiceAmongOpenDirections() {
        List<Direction> requests = new ArrayList<>();
        RandomTankController ai = new RandomTankController(new Tank(1, 1, 1f),
                cell -> true, new Random(42), requests::add);
        for (int i = 0; i < 32; i++) {
            ai.poll();
        }
        for (Direction direction : Direction.values()) {
            assertTrue(requests.contains(direction));
        }
    }
}
