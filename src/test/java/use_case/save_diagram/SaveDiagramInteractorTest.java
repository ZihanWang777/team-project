package use_case.save_diagram;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;

public class SaveDiagramInteractorTest {

    @Test
    void testSuccessfulSave() {

        FakeFileGateway gateway = new FakeFileGateway();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(gateway);

        String latexCode = "\\draw[red] (0,0) -- (3,2);";
        String path = "diagram.tex";

        SaveDiagramInputData input =
                new SaveDiagramInputData(latexCode, path);

        interactor.execute(input);

        assertEquals(latexCode, gateway.savedCode);
        assertEquals(path, gateway.savedPath);
    }

    @Test
    void testEmptyLatexCode() {

        FakeFileGateway gateway = new FakeFileGateway();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(gateway);

        SaveDiagramInputData input =
                new SaveDiagramInputData("", "diagram.tex");

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute(input));

        assertNull(gateway.savedCode);
    }

    @Test
    void testEmptyDestinationPath() {

        FakeFileGateway gateway = new FakeFileGateway();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(gateway);

        SaveDiagramInputData input =
                new SaveDiagramInputData(
                        "\\draw[red] (0,0) -- (3,2);",
                        ""
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> interactor.execute(input)
        );

        assertNull(gateway.savedPath);
    }

    @Test
    void testFileSavingFailure() {

        // Create a gateway that always fails
        SaveDiagramFileGateway failingGateway =
                new SaveDiagramFileGateway() {

                    @Override
                    public void save(String latexCode,
                                     String destinationPath)
                            throws IOException {

                        throw new IOException("Disk write failed");
                    }
                };

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(failingGateway);

        SaveDiagramInputData input =
                new SaveDiagramInputData(
                        "\\draw[red] (0,0) -- (3,2);",
                        "diagram.tex"
                );

        assertThrows(
                IllegalStateException.class,
                () -> interactor.execute(input)
        );
    }

    private static class FakeFileGateway
            implements SaveDiagramFileGateway {

        String savedCode;
        String savedPath;

        @Override
        public void save(String latexCode, String destinationPath) {
            savedCode = latexCode;
            savedPath = destinationPath;
        }
    }
}
