package data_access;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import use_case.make_diagram.MakeDiagramDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * DAO for storing and compiling LaTeX user created LaTeX code.
 * This is an in-memory implementation; file is made in a temp. directory.
 * Nothing is permanently saved here.
 */
public class DiagramFileDataAccessObject implements MakeDiagramDataAccessInterface {

    /**
     * Preview only (not part of the user's code): x and y axes with numbers and a faint grid,
     * sized to cover every shape plus one unit, always including (0,0).
     * Numbers come every 1 unit for small diagrams and further apart (5, 10, 25, 50) for big ones.
     * The grid and axis lines go behind the shapes; the numbers go on top so fills don't hide them.
     * Each entry must be a single line: append() counts lines from the end of the file.
     */
    private static final List<String> PREVIEW_AXES = List.of(
            "% ---- preview only: x and y axes ----",
            "\\pgfpointanchor{current bounding box}{south west}\\pgfgetlastxy{\\axXa}{\\axYa}",
            "\\pgfpointanchor{current bounding box}{north east}\\pgfgetlastxy{\\axXb}{\\axYb}",
            "\\pgfmathtruncatemacro{\\axXmin}{min(floor(\\axXa/1cm), 0) - 1}",
            "\\pgfmathtruncatemacro{\\axXmax}{max(ceil(\\axXb/1cm), 0) + 1}",
            "\\pgfmathtruncatemacro{\\axYmin}{min(floor(\\axYa/1cm), 0) - 1}",
            "\\pgfmathtruncatemacro{\\axYmax}{max(ceil(\\axYb/1cm), 0) + 1}",
            "\\pgfmathtruncatemacro{\\axXstep}{axisgap(\\axXmax - \\axXmin)}",
            "\\pgfmathtruncatemacro{\\axYstep}{axisgap(\\axYmax - \\axYmin)}",
            "\\pgfmathtruncatemacro{\\axXfirst}{ceil(\\axXmin/\\axXstep)*\\axXstep}",
            "\\pgfmathtruncatemacro{\\axYfirst}{ceil(\\axYmin/\\axYstep)*\\axYstep}",
            "\\begin{scope}[on background layer]",
            "  \\draw[gray!25, xstep=\\axXstep, ystep=\\axYstep] (\\axXmin,\\axYmin) grid (\\axXmax,\\axYmax);",
            "  \\draw[->, gray] (\\axXmin,0) -- (\\axXmax + 0.3,0) node[right, black] {$x$};",
            "  \\draw[->, gray] (0,\\axYmin) -- (0,\\axYmax + 0.3) node[above, black] {$y$};",
            "\\end{scope}",
            "\\tikzset{axnum/.style={font=\\scriptsize, fill=white, fill opacity=0.7, text opacity=1, inner sep=1pt}}",
            "\\pgfmathtruncatemacro{\\axT}{\\axXfirst}",
            "\\loop \\ifnum\\axT=0 \\else \\draw[gray] (\\axT,0.08) -- (\\axT,-0.08) node[below, axnum] {\\axT}; \\fi"
                    + " \\pgfmathtruncatemacro{\\axT}{\\axT + \\axXstep} \\ifnum\\axT<\\numexpr\\axXmax+1\\relax \\repeat",
            "\\pgfmathtruncatemacro{\\axT}{\\axYfirst}",
            "\\loop \\ifnum\\axT=0 \\else \\draw[gray] (0.08,\\axT) -- (-0.08,\\axT) node[left, axnum] {\\axT}; \\fi"
                    + " \\pgfmathtruncatemacro{\\axT}{\\axT + \\axYstep} \\ifnum\\axT<\\numexpr\\axYmax+1\\relax \\repeat",
            "\\node[below left, axnum] at (0,0) {0};"
    );

    /**
     * These are just the lines that are needed
     * for LaTeX to understand what this file is before we
     * start inserting entity code (plus the preview axes after it)
     */
    private static final List<String> TIKZ_BOILERPLATE = boilerplate();

    /** Lines after the shapes: one blank line, the axes, end of tikzpicture, end of document. */
    private static final int LINES_AFTER_SHAPES = 1 + PREVIEW_AXES.size() + 2;

    private static List<String> boilerplate() {
        List<String> lines = new ArrayList<>(List.of(
                "\\documentclass[tikz, border=5pt]{standalone}",
                "\\usepackage{pgfplots}",
                "\\usetikzlibrary{backgrounds}",
                // how far apart the axis numbers are, for a range of the given length
                "\\pgfmathdeclarefunction{axisgap}{1}{\\pgfmathparse{#1 <= 20 ? 1 : (#1 <= 50 ? 5 : (#1 <= 100 ? 10 : (#1 <= 250 ? 25 : 50)))}}",
                "\\begin{document}",
                "\\begin{tikzpicture}",
                "\n"
        ));
        lines.addAll(PREVIEW_AXES);
        lines.add("\\end{tikzpicture}");
        lines.add("\\end{document}");
        return List.copyOf(lines);
    }

    private static final int DPI = 300;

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

            // Makes sure this directory gets
            // deleted on program exit.
            this.latexDir.toFile().deleteOnExit();

            Files.write(this.latexFile, TIKZ_BOILERPLATE);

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

            lines = new ArrayList<>(Files.readAllLines(this.latexFile));
            lines.add(lines.size() - LINES_AFTER_SHAPES, tikzCode);
            lines.add(lines.size() - LINES_AFTER_SHAPES, "\n");
            Files.write(this.latexFile, lines);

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

    /**
     * Regenerates the LaTeX file to include only the passed
     * TikZ code.
     * @param tikzCode A list of TikZ code lines with which to
     *                 regenerate the diagram.
     */
    public void regenerate(List<String> tikzCode) {
        try {
            Files.write(this.latexFile, TIKZ_BOILERPLATE);
            this.append(tikzCode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper function for converting the LaTeX file
     * into a png file.
     * @return The compiled PDF file.
     */
    private Path toPDF() throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "pdflatex",
                "-interaction=nonstopmode", // Don't halt to ask for STDIN
                "-halt-on-error", // Kick us out on first error MAY REMOVE LATER
                "-no-shell-escape",
                "-output-directory=" + this.latexDir.toAbsolutePath(),
                this.latexFile.toAbsolutePath().toString()
        );

        pb.directory(this.latexDir.toFile());
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("LaTeX compilation timed out!");
        }

        if (process.exitValue() != 0) {
            throw new IOException(
                    "LaTeX compilation failed (exit "
                    + process.exitValue()
                    + "):\n"
                    + output
            );
        }

        String pdfFileName = this.latexFile.getFileName().toString()
                .substring(
                        0,
                        this.latexFile.getFileName().toString().lastIndexOf('.')
                )
                + ".pdf";
        return this.latexDir.resolve(pdfFileName);
    }

    public Path toPreview() {
        Path png = null;
        try {
            Path pdf = this.toPDF();
            png = this.latexDir.resolve(
                    pdf.getFileName().toString().replaceFirst("\\.pdf$", ".png")
            );

            try (PDDocument doc = Loader.loadPDF(pdf.toFile())) {
                BufferedImage image = new PDFRenderer(doc)
                        .renderImageWithDPI(0, DPI, ImageType.ARGB);
                ImageIO.write(image, "png", png.toFile());
            }

            return png;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
