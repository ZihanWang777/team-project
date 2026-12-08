package use_case.edit_element;
import data_access.InMemoryShapeDataAccessObject;
import entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryShapeDataAccessObjectTest {

    private InMemoryShapeDataAccessObject storage;
    private CurveShapeEntity first;
    private CurveShapeEntity second;

    @BeforeEach
    void setUp() {
        storage = new InMemoryShapeDataAccessObject();
        first = new CurveShapeEntity("a", "true", "#ff0000", null, new CoordinatePair(0, 0), 1, 1, 0);
        second = new CurveShapeEntity("b", "true", "#0000ff", null, new CoordinatePair(1, 1), 2, 2, 0);
        storage.add(first);
        storage.add(second);
    }

    @Test
    void addPutsShapesInOrder() {
        assertEquals(2, storage.getAllElements().size());
        assertSame(first, storage.getElement(0));
        assertSame(second, storage.getElement(1));
    }

    @Test
    void deleteRemovesTheShapeAndShiftsTheRest() {
        storage.delete(0);

        assertEquals(1, storage.getAllElements().size());
        assertSame(second, storage.getElement(0));
    }

    @Test
    void replaceSwapsTheShapeAtThatIndex() {
        CurveShapeEntity replacement = new CurveShapeEntity("c", "false", "#00ff00", null,
                new CoordinatePair(2, 2), 3, 3, 0);

        storage.replace(1, replacement);

        assertSame(first, storage.getElement(0));
        assertSame(replacement, storage.getElement(1));
        assertEquals(2, storage.getAllElements().size());
    }
}