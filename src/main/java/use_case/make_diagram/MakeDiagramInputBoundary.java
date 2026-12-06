package use_case.make_diagram;

import use_case.LaTeXTranslation.LaTeXOutputData;

public interface MakeDiagramInputBoundary {
    void execute(LaTeXOutputData tikzCode);
}
