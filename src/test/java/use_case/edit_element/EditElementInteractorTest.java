package use_case.edit_element;

import data_access.InMemoryShapeDataAccessObject;
import entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.LaTeXTranslation.CurveShapeInputData;
import use_case.LaTeXTranslation.FunctionInputData;
import use_case.LaTeXTranslation.LaTeXInputData;
import use_case.LaTeXTranslation.LineInputData;
import use_case.LaTeXTranslation.StraightShapeInputData;
import use_case.make_diagram.MakeDiagramInputBoundary;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EditElementInteractorTest {

    // ---- fakes: they record what the interactor does ----

    private static class FakePresenter implements EditElementOutputBoundary {
        EditElementOutputData success;
        String failMessage;

        @Override
        public void prepareSuccessView(EditElementOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }

    private static class FakeDiagram implements MakeDiagramInputBoundary {
        int listCalls = 0;
        List<TargetEntity> lastList;

        @Override
        public void execute(TargetEntity entity) { }

        @Override
        public void execute(List<TargetEntity> entities) {
            listCalls++;
            lastList = new ArrayList<>(entities);
        }
    }

    private InMemoryShapeDataAccessObject storage;
    private FakePresenter presenter;
    private FakeDiagram diagram;
    private EditElementInteractor interactor;

    private final List<String> originalPoints = List.of("(0,0)", "(4,0)", "(0,3)");

    @BeforeEach
    void setUp() {
        storage = new InMemoryShapeDataAccessObject();
        presenter = new FakePresenter();
        diagram = new FakeDiagram();
        interactor = new EditElementInteractor(storage, presenter, diagram);
        storage.add(triangle());   // index 0
        storage.add(circle());     // index 1
    }

    // ---- helpers ----

    private StraightShapeEntity triangle() {
        ArrayList<CoordinatePair> points = new ArrayList<>();
        points.add(new CoordinatePair(0, 0));
        points.add(new CoordinatePair(4, 0));
        points.add(new CoordinatePair(0, 3));
        return new StraightShapeEntity("tri", "true", "#ff0000", null, points);
    }

    private CurveShapeEntity circle() {
        return new CurveShapeEntity("circ", "true", "#0000ff", null,
                new CoordinatePair(0, 0), 2, 2, 0);
    }

    // CHECK: parameter order of StraightShapeInputData (Ctrl+P inside the parentheses)
    private EditElementInputData triangleEdit(String solid, String colour, List<String> points) {
        return new EditElementInputData(0,
                new StraightShapeInputData("tri", solid, colour, null, points));
    }

    // CHECK: parameter order of CurveShapeInputData
    private EditElementInputData circleEdit(String xRadius, String yRadius) {
        return new EditElementInputData(1,
                new CurveShapeInputData("circ", "true", "#0000ff", null,
                        "(0,0)", xRadius, yRadius, "0"));
    }

    // ================= DELETE =================

    @Test
    void deleteRemovesShapeAndReportsSuccess() {
        interactor.executeDelete(0);

        assertNull(presenter.failMessage);
        assertNotNull(presenter.success);
        assertTrue(presenter.success.isDeleted());
        assertEquals(0, presenter.success.getIndex());
        assertEquals(1, storage.getAllElements().size());
        assertTrue(storage.getElement(0) instanceof CurveShapeEntity);
    }

    @Test
    void deleteInvalidIndexFailsAndChangesNothing() {
        interactor.executeDelete(-1);
        assertEquals("Not a valid choice!", presenter.failMessage);
        assertNull(presenter.success);

        presenter.failMessage = null;
        interactor.executeDelete(2);          // valid indexes are 0 and 1
        assertEquals("Not a valid choice!", presenter.failMessage);

        assertEquals(2, storage.getAllElements().size());
        assertEquals(0, diagram.listCalls);
    }

    @Test
    void deleteRefreshesDiagramWithRemainingShapes() {
        interactor.executeDelete(0);

        assertEquals(1, diagram.listCalls);
        assertEquals(1, diagram.lastList.size());
        assertTrue(diagram.lastList.get(0) instanceof CurveShapeEntity);
    }

    @Test
    void deletingTheLastShapeGivesAnEmptyListAndStillRefreshes() {
        interactor.executeDelete(0);
        interactor.executeDelete(0);

        assertEquals(0, storage.getAllElements().size());
        assertEquals(0, presenter.success.getRemainingShapes().size());
        assertEquals(2, diagram.listCalls);
        assertTrue(diagram.lastList.isEmpty());
    }

    // ================= EDIT: success =================

    @Test
    void editingPointsReplacesTheShape() {
        interactor.executeEdit(triangleEdit("true", "#ff0000",
                List.of("(0,0)", "(4,0)", "(0,5)")));

        assertNull(presenter.failMessage);
        assertFalse(presenter.success.isDeleted());
        assertEquals(0, presenter.success.getIndex());
        StraightShapeEntity updated = (StraightShapeEntity) storage.getElement(0);
        assertEquals(5.0, updated.getEdges().get(2).getYAxis(), 1e-9);
        assertEquals(2, storage.getAllElements().size());
    }

    @Test
    void editingOnlyTheColourIsAllowed() {
        interactor.executeEdit(triangleEdit("true", "#00ff00", originalPoints));

        assertNull(presenter.failMessage);
        assertNotNull(presenter.success);
        assertEquals(255, storage.getElement(0).getStyle().getLineColor().getGreen());
    }

    @Test
    void editingOnlyTheLineStyleIsAllowed() {
        interactor.executeEdit(triangleEdit("false", "#ff0000", originalPoints));

        assertNull(presenter.failMessage);
        assertEquals("false", storage.getElement(0).getStyle().getSolid());
    }

    @Test
    void editingACurveRadiusWorks() {
        interactor.executeEdit(circleEdit("3", "2"));

        assertNull(presenter.failMessage);
        CurveShapeEntity updated = (CurveShapeEntity) storage.getElement(1);
        assertEquals(3.0, updated.getXRadius(), 1e-9);
    }

    @Test
    void successfulEditRefreshesTheDiagramOnce() {
        interactor.executeEdit(triangleEdit("true", "#ff0000",
                List.of("(0,0)", "(4,0)", "(0,5)")));

        assertEquals(1, diagram.listCalls);
        assertEquals(2, diagram.lastList.size());
    }

    // ================= EDIT: failures =================

    @Test
    void editingWithNoChangeIsRejected() {
        TargetEntity before = storage.getElement(0);

        interactor.executeEdit(triangleEdit("true", "#ff0000", originalPoints));

        assertEquals("Please change at least one field before saving.", presenter.failMessage);
        assertNull(presenter.success);
        assertSame(before, storage.getElement(0));
        assertEquals(0, diagram.listCalls);
    }

    @Test
    void editingACurveWithNoChangeIsRejected() {
        interactor.executeEdit(circleEdit("2", "2"));

        assertEquals("Please change at least one field before saving.", presenter.failMessage);
    }

    @Test
    void editingToInvalidGeometryIsRejected() {
        TargetEntity before = storage.getElement(0);

        interactor.executeEdit(triangleEdit("true", "#ff0000", List.of("(0,0)", "(4,0)")));

        assertEquals("you have less than three points", presenter.failMessage);
        assertNull(presenter.success);
        assertSame(before, storage.getElement(0));
        assertEquals(0, diagram.listCalls);
    }

    @Test
    void editingWithCollinearPointsIsRejected() {
        interactor.executeEdit(triangleEdit("true", "#ff0000",
                List.of("(0,0)", "(1,0)", "(2,0)")));

        assertNotNull(presenter.failMessage);
        assertNull(presenter.success);
    }

    @Test
    void editingWithBadNumbersIsRejected() {
        TargetEntity before = storage.getElement(0);

        interactor.executeEdit(triangleEdit("true", "#ff0000", List.of("(a,b)", "(4,0)", "(0,3)")));

        assertNotNull(presenter.failMessage);
        assertSame(before, storage.getElement(0));
    }

    @Test
    void editingWithABadColourIsRejected() {
        interactor.executeEdit(triangleEdit("true", "red", originalPoints));

        assertNotNull(presenter.failMessage);
        assertNull(presenter.success);
    }

    @Test
    void editingAnInvalidIndexIsRejected() {
        // CHECK: same constructor as in triangleEdit
        EditElementInputData data = new EditElementInputData(5,
                new StraightShapeInputData("tri", "true", "#ff0000", null,
                        List.of("(0,0)", "(4,0)", "(0,5)")));

        interactor.executeEdit(data);

        assertEquals("Not a valid choice!", presenter.failMessage);
        assertEquals(0, diagram.listCalls);
    }

    @Test
    void unchangedFunctionIsRejectedButChangingItsDomainRefreshesTheDiagram() {
        var original = new FunctionEntity("plot", "solid", "#000000", "x", 0, 1);
        storage.add(original);

        interactor.executeEdit(new EditElementInputData(2,
                new FunctionInputData("plot", "solid", "#000000", "x", "0", "1")));
        assertEquals("Please change at least one field before saving.", presenter.failMessage);
        assertSame(original, storage.getElement(2));
        assertEquals(0, diagram.listCalls);

        interactor.executeEdit(new EditElementInputData(2,
                new FunctionInputData("plot", "solid", "#000000", "x", "0", "2")));
        var updated = assertInstanceOf(FunctionEntity.class, storage.getElement(2));
        assertEquals(2, updated.getXMax());
        assertSame(updated, diagram.lastList.get(2));
        assertEquals(1, diagram.listCalls);
        assertNotNull(presenter.success);
    }

    @Test
    void unchangedLineIsRejectedButMovingItsControlPointRefreshesTheDiagram() {
        var original = new LineEntity("line", "solid", "#000000",
                new ArrayList<>(List.of(new CoordinatePair(0, 0), new CoordinatePair(4, 0))),
                new ArrayList<>(List.of(new CoordinatePair(2, 1))));
        storage.add(original);
        var endpoints = List.of("(0,0)", "(4,0)");

        interactor.executeEdit(new EditElementInputData(2,
                new LineInputData("line", "solid", "#000000", endpoints, List.of("(2,1)"))));
        assertEquals("Please change at least one field before saving.", presenter.failMessage);
        assertSame(original, storage.getElement(2));
        assertEquals(0, diagram.listCalls);

        interactor.executeEdit(new EditElementInputData(2,
                new LineInputData("line", "solid", "#000000", endpoints, List.of("(2,3)"))));
        var updated = assertInstanceOf(LineEntity.class, storage.getElement(2));
        assertEquals(List.of(new CoordinatePair(2, 3)), updated.getMidPoints());
        assertSame(updated, diagram.lastList.get(2));
        assertEquals(1, diagram.listCalls);
        assertNotNull(presenter.success);
    }

    @Test
    void unsupportedShapeInputLeavesStorageAndDiagramUntouched() {
        TargetEntity original = storage.getElement(0);
        var unsupported = new LaTeXInputData("other", "solid", "#000000", null) { };

        interactor.executeEdit(new EditElementInputData(0, unsupported));

        assertEquals("unknown entity type", presenter.failMessage);
        assertSame(original, storage.getElement(0));
        assertEquals(0, diagram.listCalls);
        assertNull(presenter.success);
    }
}
