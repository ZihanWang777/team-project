package use_case.make_diagram;

public interface MakeDiagramDataAccessInterface {

    /**
     * Appends the input string to the LaTeX file.
     * @param tikzCode a single line of TikZ code, formatted as a String
     */
    void append(String tikzCode);
}
