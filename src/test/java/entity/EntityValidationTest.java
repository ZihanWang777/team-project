package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityValidationTest {
    private static final CoordinatePair ORIGIN = new CoordinatePair(0, 0);
    private static final CoordinatePair RIGHT = new CoordinatePair(2, 0);
    private static final CoordinatePair TOP = new CoordinatePair(0, 2);

    @Test
    void coordinateEqualityAndHashSupportDuplicateVertexDetection() {
        CoordinatePair copy = new CoordinatePair(0, 0);
        assertEquals(ORIGIN, ORIGIN);
        assertNotEquals(ORIGIN, "(0,0)");
        assertEquals(ORIGIN, copy);
        assertEquals(ORIGIN.hashCode(), copy.hashCode());
        assertNotEquals(ORIGIN, RIGHT);
        assertNotEquals(ORIGIN, TOP);
    }

    @ParameterizedTest
    @ValueSource(strings = {"12ABFF", "#123", "#00000G"})
    void rejectsMalformedColors(String color) {
        assertThrows(IllegalArgumentException.class, () -> new RGBColor(color));
    }

    @Test
    void keepsShapeStyleAndVertices() {
        var points = new ArrayList<>(List.of(ORIGIN, RIGHT, TOP));
        var triangle = new StraightShapeEntity("triangle", "dashed", "#12ABFF", "#002040", points);

        assertEquals(points, triangle.getEdges());
        Style style = triangle.getStyle();
        assertEquals("triangle", style.getName());
        assertEquals("dashed", style.getSolid());
        assertEquals(18, style.getLineColor().getRed());
        assertEquals(171, style.getLineColor().getGreen());
        assertEquals(255, style.getLineColor().getBlue());
        assertEquals(64, style.getFillColor().getBlue());
    }

    @Test
    void rejectsTooFewDuplicateAndCollinearVertices() {
        assertInvalidPolygon("you have less than three points", ORIGIN, RIGHT);
        assertInvalidPolygon("two of your points are the same", ORIGIN, RIGHT, new CoordinatePair(0, 0));
        assertInvalidPolygon("you have three points on a line", ORIGIN, RIGHT, new CoordinatePair(4, 0));
        assertInvalidPolygon("you have three points on a line", ORIGIN, TOP, new CoordinatePair(0, 4));
    }

    private void assertInvalidPolygon(String message, CoordinatePair... points) {
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> new StraightShapeEntity("polygon", "solid", "#000000", null,
                        new ArrayList<>(List.of(points)))).getMessage());
    }

    @ParameterizedTest
    @CsvSource({
        "0, 1, 0, you have non-positive x-radius value.",
        "1, -1, 0, you have non-positive y-radius value.",
        "1, 1, -1, 'invalid degree, 0<=degree<360'",
        "1, 1, 360, 'invalid degree, 0<=degree<360'"
    })
    void rejectsInvalidEllipseDimensions(double x, double y, double rotation, String message) {
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> new CurveShapeEntity("ellipse", "solid", "#000000", null,
                        ORIGIN, x, y, rotation)).getMessage().startsWith(message));
    }

    @Test
    void rejectsWrongNumberOfLineEndpointsAndControlPoints() {
        var endpoints = new ArrayList<>(List.of(ORIGIN, RIGHT));
        assertThrows(IllegalArgumentException.class,
                () -> new LineEntity("line", "solid", "#000000", new ArrayList<>(List.of(ORIGIN)),
                        new ArrayList<>()));
        assertThrows(IllegalArgumentException.class,
                () -> new LineEntity("line", "solid", "#000000", endpoints,
                        new ArrayList<>(List.of(ORIGIN, RIGHT, TOP))));
    }

    @ParameterizedTest
    @CsvSource({"'', secret, Username cannot be empty", "ada, '', Password cannot be empty"})
    void rejectsEmptyCredentials(String name, String password, String message) {
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> new UserFactory().create(name, password)).getMessage());
    }
}
