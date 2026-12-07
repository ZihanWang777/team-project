package use_case.make_diagram;

import java.util.List;

public interface MakeDiagramDataAccessInterface {

    /**
     * Appends the input string to the LaTeX file.
     * @param tikzCode a single line of TikZ code, formatted as a String
     */
    void append(String tikzCode);

    void append(List<String> tikzCode);
}
