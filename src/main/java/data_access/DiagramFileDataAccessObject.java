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
            lines.add(lines.size()-3, tikzCode);
            lines.add(lines.size()-3, "\n");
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
