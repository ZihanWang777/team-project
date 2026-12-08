package use_case.edit_element;
import interface_adapter.edit_element.*;
import org.junit.jupiter.api.Test;
import entity.TargetEntity;
import use_case.LaTeXTranslation.LaTeXInputData;
import use_case.LaTeXTranslation.StraightShapeInputData;
import use_case.edit_element.EditElementInputBoundary;
import use_case.edit_element.EditElementInputData;
import use_case.edit_element.EditElementOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class EditElementAdaptersTest {

    // ---- Presenter + ViewModel ----

    @Test
    void successUpdatesTheStateAndNotifiesListeners() {
        EditElementViewModel viewModel = new EditElementViewModel();
        AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(notifications::incrementAndGet);

        List<TargetEntity> shapes = new ArrayList<>();
        new EditElementPresenter(viewModel)
                .prepareSuccessView(new EditElementOutputData(1, shapes, true));

        EditElementState state = viewModel.getState();
        assertEquals(1, state.getIndex());
        assertTrue(state.isDeleted());
        assertSame(shapes, state.getCurrentShapes());
        assertEquals("", state.getErrorMessage());
        assertEquals(1, notifications.get());
    }

    @Test
    void failureSetsTheErrorMessageAndNotifies() {
        EditElementViewModel viewModel = new EditElementViewModel();
        AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(notifications::incrementAndGet);

        new EditElementPresenter(viewModel).prepareFailView("something went wrong");

        assertEquals("something went wrong", viewModel.getState().getErrorMessage());
        assertEquals(1, notifications.get());
    }

    @Test
    void aSuccessAfterAFailureClearsTheErrorMessage() {
        EditElementViewModel viewModel = new EditElementViewModel();
        EditElementPresenter presenter = new EditElementPresenter(viewModel);

        presenter.prepareFailView("oops");
        presenter.prepareSuccessView(new EditElementOutputData(0, new ArrayList<>(), false));

        assertEquals("", viewModel.getState().getErrorMessage());
    }

    @Test
    void aRemovedListenerIsNoLongerNotified() {
        EditElementViewModel viewModel = new EditElementViewModel();
        AtomicInteger notifications = new AtomicInteger();
        EditElementViewModelListener listener = notifications::incrementAndGet;

        viewModel.addListener(listener);
        viewModel.removeListener(listener);
        viewModel.notifyStateChanged();

        assertEquals(0, notifications.get());
    }

    @Test
    void aListenerCanRemoveItselfWhileBeingNotified() {
        EditElementViewModel viewModel = new EditElementViewModel();
        // this is what the edit dialog does when it closes
        viewModel.addListener(new EditElementViewModelListener() {
            @Override
            public void stateChanged() {
                viewModel.removeListener(this);
            }
        });

        assertDoesNotThrow(viewModel::notifyStateChanged);
    }

    // ---- Controller ----

    private static class RecordingBoundary implements EditElementInputBoundary {
        EditElementInputData lastEdit;
        int lastDeleteIndex = -1;

        @Override
        public void executeEdit(EditElementInputData inputData) {
            lastEdit = inputData;
        }

        @Override
        public void executeDelete(int index) {
            lastDeleteIndex = index;
        }
    }

    @Test
    void controllerPassesTheEditToTheUseCase() {
        RecordingBoundary boundary = new RecordingBoundary();
        EditElementController controller = new EditElementController(boundary);
        // CHECK: parameter order of StraightShapeInputData
        LaTeXInputData data = new StraightShapeInputData("tri", "true", "#ff0000", null,
                List.of("(0,0)", "(4,0)", "(0,3)"));

        controller.executeEdit(2, data);

        assertEquals(2, boundary.lastEdit.getIndex());
        assertSame(data, boundary.lastEdit.getNewShapes());
    }

    @Test
    void controllerPassesTheDeleteToTheUseCase() {
        RecordingBoundary boundary = new RecordingBoundary();

        new EditElementController(boundary).executeDelete(3);

        assertEquals(3, boundary.lastDeleteIndex);
    }
}