package use_case.make_diagram;

import java.nio.file.Path;
import java.util.List;

public interface MakeDiagramDataAccessInterface {

    /**
     * Appends the input string to the LaTeX file.
     * @param tikzCode a single line of TikZ code, formatted as a String
     */
    void append(String tikzCode);

    /**
     * Regenerates the diagram from scratch, filling it with
     * a given list of TikZ code lines.
     * @param tikzCode A list of TikZ code lines with which to
     *                 regenerate the diagram.
     */
    void regenerate(List<String> tikzCode);

    Path toPreview();
}
