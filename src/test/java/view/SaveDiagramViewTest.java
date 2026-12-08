
package view;

import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import org.junit.jupiter.api.Test;
import use_case.save_diagram.SaveDiagramInputBoundary;

import interface_adapter.LaTeXTranslation.LaTeXPresenter;
import use_case.LaTeXTranslation.LaTeXOutputData;
import static org.junit.jupiter.api.Assertions.assertNull;

import interface_adapter.save_diagram.SaveDiagramController;
import use_case.save_diagram.SaveDiagramInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SaveDiagramViewTest {

    @Test
    void testViewReceivesLaTeXUpdates() {
        LaTeXViewModel viewModel = new LaTeXViewModel();

        // Fake interactor, no real file is saved
        SaveDiagramInputBoundary fakeInteractor = input -> {
        };
        SaveDiagramController controller =
                new SaveDiagramController(fakeInteractor);

        SaveDiagramView saveView =
                new SaveDiagramView(controller);

        saveView.connectToLaTeXViewModel(viewModel);

        String code = "\\draw (0,0) -- (2,2);";

        // Simulate the LaTeXPresenter updating the ViewModel
        viewModel.getState().setLatexCode(code);
        viewModel.notifyStateChanged();

        assertEquals(code, getLatexCode(saveView));
    }

    private String getLatexCode(SaveDiagramView view) {
        try {
            java.lang.reflect.Field field =
                    SaveDiagramView.class.getDeclaredField("latexCode");
            field.setAccessible(true);
            return (String) field.get(view);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void testPresenterUpdatesSaveDiagramView() {
        // 1. Create a shared ViewModel
        LaTeXViewModel viewModel = new LaTeXViewModel();

        // 2. Set up the Save Diagram use case
        SaveDiagramInputBoundary fakeInteractor = input -> {
        };
        SaveDiagramController controller =
                new SaveDiagramController(fakeInteractor);

        SaveDiagramView saveView =
                new SaveDiagramView(controller);

        saveView.connectToLaTeXViewModel(viewModel);

        // 3. Set up the real LaTeXPresenter
        LaTeXPresenter presenter = new LaTeXPresenter(viewModel);

        // 4. Simulate successful LaTeX translation
        String code = "\\draw (0,0) -- (3,3);";
        presenter.prepareSuccessView(new LaTeXOutputData(code));

        // 5. Verify the ViewModel was updated
        assertEquals(code, viewModel.getState().getLatexCode());

        // 6. Verify the Save Diagram View received the update
        assertEquals(code, getLatexCode(saveView));

        // 7. Verify there is no error
        assertNull(viewModel.getState().getErrorMessage());
    }
}
