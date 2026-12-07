package data_access;

import use_case.save_diagram.SaveDiagramFileGateway;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LocalDiagramFileDataAccessObject
        implements SaveDiagramFileGateway {

    @Override
    public void save(String latexCode, String destinationPath)
            throws IOException {

        Path path = Path.of(destinationPath);

        Files.writeString(
                path,
                latexCode,
                StandardCharsets.UTF_8
        );
    }
}
