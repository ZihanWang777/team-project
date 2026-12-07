
package use_case.save_diagram;

import data_access.LocalDiagramFileDataAccessObject;
import interface_adapter.save_diagram.SaveDiagramController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SaveDiagramSmokeTest {

    public static void main(String[] args) throws IOException {

        // Step 1: Create some example TikZ code
        String latexCode =
                "\\begin{tikzpicture}\n"
                        + "\\draw[red] (0,0) -- (3,2);\n"
                        + "\\end{tikzpicture}\n";

        // Step 2: Create a temporary destination file
        Path path = Files.createTempFile(
                "tikz-test-", ".tex"
        );

        // Step 3: Connect our classes
        LocalDiagramFileDataAccessObject dao =
                new LocalDiagramFileDataAccessObject();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(dao);

        SaveDiagramController controller =
                new SaveDiagramController(interactor);

        try {
            // Step 4: Execute the Save use case
            controller.execute(latexCode, path.toString());

            // Step 5: Read the saved file
            String savedCode = Files.readString(path);

            // Step 6: Check the result
            if (!latexCode.equals(savedCode)) {
                throw new AssertionError(
                        "Saved content does not match!"
                );
            }

            System.out.println("SAVE TEST PASSED!");
        }
        finally {
            Files.deleteIfExists(path);
        }
    }
}
