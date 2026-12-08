package use_case.save_diagram;

import java.io.IOException;

public interface SaveDiagramFileGateway {

    void save(String latexCode, String destinationPath)
            throws IOException;

}
