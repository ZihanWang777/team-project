package view;

import java.awt.datatransfer.StringSelection;
import interface_adapter.save_diagram.SaveDiagramController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

public class SaveDiagramView extends JPanel {

    private final SaveDiagramController controller;
    private String latexCode = "";
    private Supplier<String> diagramCodeSupplier;

    public SaveDiagramView(SaveDiagramController controller) {
        this.controller = controller;

        setLayout(new FlowLayout());

        JButton saveButton = new JButton("Save Diagram");
        add(saveButton);

        saveButton.addActionListener(e -> saveDiagram());
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control S"), "saveDiagram");
        getActionMap().put("saveDiagram", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                saveButton.doClick();
            }
        });

        JButton copyButton = new JButton("Copy TikZ Code");
        add(copyButton);
        copyButton.addActionListener(e -> copyDiagram());
    }

    public void setLatexCode(String latexCode) {
        this.latexCode = latexCode;
    }


    public void setDiagramCodeSupplier(Supplier<String> supplier) {
        this.diagramCodeSupplier = supplier;
    }

    private String getCurrentDiagramCode() {
        if (diagramCodeSupplier != null) {
            return diagramCodeSupplier.get();
        }
        return latexCode;
    }


    public void connectToLaTeXViewModel(LaTeXViewModel viewModel) {

        setLatexCode(viewModel.getState().getLatexCode());

        viewModel.addListeners(() -> {
            setLatexCode(viewModel.getState().getLatexCode());
        });
    }


    private void saveDiagram() {
        String currentCode = getCurrentDiagramCode();
        if (currentCode == null || currentCode.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No diagram to save!"
            );
            return;
        }

        File destination = chooseDestination("diagram.tex", ".tex");
        if (destination == null) {
            return;
        }
        try {
            controller.saveStandalone(currentCode, destination.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Diagram saved successfully!");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File chooseDestination(String filename, String extension) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(filename));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        String path = chooser.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase(Locale.ROOT).endsWith(extension)) {
            path += extension;
        }
        File destination = new File(path);
        if (destination.exists() && JOptionPane.showConfirmDialog(this, "Overwrite existing file?",
                "Confirm Save", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return destination;
    }

    public void setPreviewExporter(Supplier<Callable<Path>> snapshot) {
        JButton button = new JButton("Save Preview (PNG)");
        add(button);
        button.addActionListener(event -> {
            Callable<Path> render = snapshot.get();
            if (render == null) {
                JOptionPane.showMessageDialog(this, "No diagram to save!");
                return;
            }
            File destination = chooseDestination("diagram.png", ".png");
            if (destination == null) {
                return;
            }

            button.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    Files.copy(render.call(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    return null;
                }

                @Override
                protected void done() {
                    button.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(SaveDiagramView.this, "Preview saved successfully!");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException e) {
                        JOptionPane.showMessageDialog(SaveDiagramView.this,
                                "Couldn't save the preview. Check that pdflatex is installed and the diagram compiles.\n"
                                        + e.getCause().getMessage(),
                                "Save Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });
    }

    private void copyDiagram() {
        String currentCode = getCurrentDiagramCode();
        if (currentCode == null || currentCode.isBlank()) {
            JOptionPane.showMessageDialog(this, "No diagram to copy!");
            return;
        }

        try {
            StringSelection selection = new StringSelection(currentCode);

            Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(selection, null);

            JOptionPane.showMessageDialog(
                    this, "TikZ code copied to clipboard!"
            );
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this, "Clipboard is currently unavailable."
            );
        }
    }
}
