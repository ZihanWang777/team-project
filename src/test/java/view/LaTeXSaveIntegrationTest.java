
package view;

import data_access.FileUserDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import data_access.LocalDiagramFileDataAccessObject;
import entity.TargetEntity;
import entity.User;
import entity.UserFactory;
import interface_adapter.LaTeXTranslation.LaTeXPresenter;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import interface_adapter.save_diagram.SaveDiagramController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.LaTeXTranslation.CurveShapeInputData;
import use_case.LaTeXTranslation.FunctionInputData;
import use_case.LaTeXTranslation.LaTeXInputData;
import use_case.LaTeXTranslation.LaTeXInteractor;
import use_case.LaTeXTranslation.LaTeXTranslationHelpers;
import use_case.LaTeXTranslation.LineInputData;
import use_case.LaTeXTranslation.StraightShapeInputData;
import use_case.make_diagram.MakeDiagramInputBoundary;
import use_case.save_diagram.DiagramTikZAssembler;
import use_case.save_diagram.SaveDiagramInteractor;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LaTeXSaveIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void testTranslationFailureClearsSaveCode() throws Exception {

        // 1. Create shared ViewModel
        LaTeXViewModel viewModel = new LaTeXViewModel();

        // 2. Create real Presenter
        LaTeXPresenter presenter =
                new LaTeXPresenter(viewModel);

        // 3. Create SaveDiagramView
        SaveDiagramInteractor saveInteractor =
                new SaveDiagramInteractor(
                        new LocalDiagramFileDataAccessObject()
                );

        SaveDiagramController saveController =
                new SaveDiagramController(saveInteractor);

        SaveDiagramView saveView =
                new SaveDiagramView(saveController);

        saveView.connectToLaTeXViewModel(viewModel);

        // 4. Simulate a successful translation
        presenter.prepareSuccessView(
                new use_case.LaTeXTranslation.LaTeXOutputData(
                        "\\draw (0,0) -- (2,2);"
                )
        );

        // 5. Simulate a translation failure
        presenter.prepareFailView("Invalid shape input");

        // 6. Verify the error was recorded
        assertEquals(
                "Invalid shape input",
                viewModel.getState().getErrorMessage()
        );

        // 7. Verify the previous TikZ code was cleared
        assertNull(viewModel.getState().getLatexCode());

        // 8. Verify SaveDiagramView received the update
        Field field =
                SaveDiagramView.class.getDeclaredField("latexCode");

        field.setAccessible(true);

        String codeInSaveView =
                (String) field.get(saveView);

        assertNull(codeInSaveView);
    }

    @Test
    void testTranslateAndSaveDiagram() throws Exception {

        // 1. Create a shared LaTeXViewModel
        LaTeXViewModel viewModel = new LaTeXViewModel();

        // 2. Connect the real LaTeX use case
        LaTeXPresenter presenter =
                new LaTeXPresenter(viewModel);

        // a signed-in user to keep the shape, and no preview (not needed here)
        InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
        users.save(new User("tester", "password"));
        users.setCurrentUsername("tester");
        MakeDiagramInputBoundary noPreview = new MakeDiagramInputBoundary() {
            @Override
            public void execute(TargetEntity entity) {
            }

            @Override
            public void execute(List<TargetEntity> entities) {
            }
        };

        LaTeXInteractor latexInteractor =
                new LaTeXInteractor(presenter, users, noPreview);

        // 3. Connect the real Save Diagram use case
        SaveDiagramInteractor saveInteractor =
                new SaveDiagramInteractor(
                        new LocalDiagramFileDataAccessObject()
                );

        SaveDiagramController saveController =
                new SaveDiagramController(saveInteractor);

        SaveDiagramView saveView =
                new SaveDiagramView(saveController);

        // 4. Register the listener BEFORE translation
        saveView.connectToLaTeXViewModel(viewModel);

        // 5. Create a line using actual input data
        LineInputData input = new LineInputData(
                "Test Line",
                "solid",
                "#FF0000",
                List.of("(0,0)", "(3,2)"),
                List.of()
        );

        // 6. Execute LaTeX translation
        latexInteractor.execute(input);

        // 7. Verify TikZ code was generated
        String generatedCode =
                viewModel.getState().getLatexCode();

        assertNotNull(generatedCode);
        assertTrue(generatedCode.contains("\\draw"));
        assertTrue(generatedCode.contains("(0.0,0.0)"));
        assertTrue(generatedCode.contains("(3.0,2.0)"));
        assertEquals(1, users.get("tester").getEntities().size());

        // 8. Verify SaveDiagramView received the update
        // through the Observer Pattern
        Field field =
                SaveDiagramView.class.getDeclaredField("latexCode");

        field.setAccessible(true);

        String codeInSaveView =
                (String) field.get(saveView);

        assertEquals(generatedCode, codeInSaveView);

        // 9. Save the generated TikZ code
        Path outputFile = tempDir.resolve("diagram.tex");

        saveController.execute(
                generatedCode,
                outputFile.toString()
        );

        // 10. Verify the file was created
        assertTrue(Files.exists(outputFile));

        // 11. Verify the saved content
        String savedCode = Files.readString(outputFile);

        assertEquals(generatedCode, savedCode);
    }

    @Test
    void testTranslateAndSaveCurrentUsersShapes() throws Exception {
        UserFactory factory = new UserFactory();
        FileUserDataAccessObject users =
                new FileUserDataAccessObject(tempDir.resolve("users.csv").toString(), factory);
        User user = factory.create("artist", "password");
        users.save(user);
        users.setCurrentUsername(user.getName());

        LaTeXViewModel viewModel = new LaTeXViewModel();
        LaTeXInteractor translator = new LaTeXInteractor(new LaTeXPresenter(viewModel), users);
        List<LaTeXInputData> shapes = List.of(
                new LineInputData("Line", "solid", "#FF0000", List.of("(0,0)", "(3,2)"), List.of()),
                new FunctionInputData("Function", "solid", "#FF0000", "x", "0", "2"),
                new StraightShapeInputData("Triangle", "solid", "#FF0000", "#FFFFFF",
                        List.of("(0,0)", "(1,0)", "(1,1)")),
                new CurveShapeInputData("Ellipse", "solid", "#FF0000", "#FFFFFF", "(0,0)", "2", "1", "0")
        );

        List<String> translatedCodes = shapes.stream().map(shape -> {
            translator.execute(shape);
            String code = viewModel.getState().getLatexCode();
            assertNotNull(code, viewModel.getState().getErrorMessage());
            return code;
        }).toList();

        List<String> storedCodes = users.get(user.getName()).getEntities().stream()
                .map(entity -> LaTeXTranslationHelpers.convert(entity).getLatexCode())
                .toList();
        assertEquals(translatedCodes, storedCodes);

        String diagram = new DiagramTikZAssembler().assemble(storedCodes);
        Path output = tempDir.resolve("full-diagram.tex");
        SaveDiagramController controller =
                new SaveDiagramController(new SaveDiagramInteractor(new LocalDiagramFileDataAccessObject()));
        controller.saveStandalone(diagram, output.toString());

        assertEquals("\\documentclass{standalone}\n\\usepackage{tikz}\n\\begin{document}\n"
                + "\\begin{tikzpicture}\n" + String.join("\n", translatedCodes)
                + "\n\\end{tikzpicture}\n\\end{document}\n", Files.readString(output));
    }
}
