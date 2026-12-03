package use_case.save_diagram;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
