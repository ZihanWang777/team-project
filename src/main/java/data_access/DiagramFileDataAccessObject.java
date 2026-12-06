package data_access;

import use_case.make_diagram.MakeDiagramDataAccessInterface;

import java.nio.file.*;
import java.io.IOException;
import java.util.List;

/**
 * DAO for storing and compiling LaTeX user created LaTeX code.
 * This is an in-memory implementation; file is made in a temp. directory.
 * Nothing is permanently saved here.
 */
public class DiagramFileDataAccessObject implements MakeDiagramDataAccessInterface {

    /**
     * These are just the lines that are needed
     * for LaTeX to understand what this file is before we
     * start inserting entity code
     */
    private static final List<String> TIKZ_BOILERPLATE = List.of(
            "\\documentclass[tikz, border=5pt]{standalone}",
            "\\usepackage{pgfplots}",
            "\\begin{document}",
            "\\begin{tikzpicture}",
            "\n",
            "\\end{tikzpicture}",
            "\\end{document}"
    );

    private Path latexDir;
    private Path latexFile;

    /**
     * Creates a temp. directory and LaTeX file for
     * compiling into the desired diagram.
     */
    public DiagramFileDataAccessObject() {
        try {

            this.latexDir = Files.createTempDirectory("diagram-");
            this.latexFile = Files.createTempFile(this.latexDir, "diagram-", ".tex");
            latexDir.toFile().deleteOnExit();

            Files.write(latexFile, TIKZ_BOILERPLATE);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public DiagramFileDataAccessObject(String tikzCode) {
        this();
        this.append(tikzCode);
    }

    public DiagramFileDataAccessObject(List<String> tikzCode) {
        this();
        this.append(tikzCode);
    }

    /**
     * Appends a single entity's TikZ code line to the pre-existing LaTeX file
     * @param tikzCode a single line of TikZ code, formatted as a String
     */
    public void append(String tikzCode) {
        List<String> lines = null;
        try {

            lines = Files.readAllLines(this.latexFile);
            lines.add(lines.size()-3, tikzCode);
            lines.add(lines.size()-3, "\n");
            Files.write(latexFile, lines);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Appends a list of entities' TikZ lines to the pre-existing LaTeX file.
     * @param tikzCode A list of TikZ lines, each representing a separate entity.
     */
    public void append(List<String> tikzCode) {
        for (String line : tikzCode) {
            this.append(line);
        }
    }
}
