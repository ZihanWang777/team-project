package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StraightShapeEntityTest {

    // ---- helpers ----

    private static ArrayList<CoordinatePair> points(double... xy) {
        ArrayList<CoordinatePair> result = new ArrayList<>();
        for (int i = 0; i < xy.length; i += 2) {
            result.add(new CoordinatePair(xy[i], xy[i + 1]));
        }
        return result;
    }

    private static StraightShapeEntity shape(ArrayList<CoordinatePair> cps) {
        return new StraightShapeEntity("s", "solid", "#000000", null, cps);
    }

    /** True if {@code actual} goes around the same points in the same cycle as {@code expected}, either direction. */
    private static boolean sameLoop(List<CoordinatePair> expected, List<CoordinatePair> actual) {
        int n = expected.size();
        if (actual.size() != n) {
            return false;
        }
        for (int start = 0; start < n; start++) {
            boolean forward = true;
            boolean backward = true;
            for (int k = 0; k < n; k++) {
                forward &= expected.get(k).equals(actual.get((start + k) % n));
                backward &= expected.get(k).equals(actual.get(((start - k) % n + n) % n));
            }
            if (forward || backward) {
                return true;
            }
        }
        return false;
    }

    // ---- sides that cross get untangled ----

    @Test
    void bowTieBecomesSquare() {
        StraightShapeEntity s = shape(points(0, 0, 2, 2, 2, 0, 0, 2));
        assertEquals(points(0, 0, 2, 0, 2, 2, 0, 2), s.getEdges());
    }

    @Test
    void starOrderBecomesPentagon() {
        // the corners of a pentagon, typed in star order (every second corner)
        ArrayList<CoordinatePair> pentagon = points(0, 0, 4, 0, 5, 3, 2, 5, -1, 3);
        ArrayList<CoordinatePair> star = points(0, 0, 5, 3, -1, 3, 4, 0, 2, 5);
        assertTrue(sameLoop(pentagon, shape(star).getEdges()), "got " + shape(star).getEdges());
    }

    @Test
    void untanglingDoesNotLoseOrAddPoints() {
        ArrayList<CoordinatePair> zigzag = points(0, 0, 3, 3, 3, 0, 0, 3, 1, 5, 2, -2);
        StraightShapeEntity s = shape(zigzag);
        assertEquals(zigzag.size(), s.getEdges().size());
        assertTrue(s.getEdges().containsAll(zigzag));
    }

    // ---- shapes whose sides don't cross keep the user's order ----

    @Test
    void lShapeKeepsItsOrder() {
        ArrayList<CoordinatePair> l = points(0, 0, 2, 0, 2, 1, 1, 1, 1, 2, 0, 2);
        assertEquals(l, shape(l).getEdges());
    }

    @Test
    void triangleKeepsItsOrder() {
        ArrayList<CoordinatePair> t = points(0, 0, 2, 0, 1, 2);
        assertEquals(t, shape(t).getEdges());
    }

    @Test
    void doesNotChangeTheListPassedIn() {
        ArrayList<CoordinatePair> bowTie = points(0, 0, 2, 2, 2, 0, 0, 2);
        shape(bowTie);
        assertEquals(points(0, 0, 2, 2, 2, 0, 0, 2), bowTie);
    }

    // ---- the existing checks still apply ----

    @Test
    void threeNeighboursOnALineStillRejected() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> shape(points(0, 0, 1, 0, 2, 0, 1, 1)));
        assertEquals("you have three points on a line", e.getMessage());
    }

    @Test
    void samePointTwiceStillRejected() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> shape(points(0, 0, 1, 0, 0, 0)));
        assertEquals("two of your points are the same", e.getMessage());
    }
}
