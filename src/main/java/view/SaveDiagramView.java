package view;

import java.awt.datatransfer.StringSelection;
import interface_adapter.save_diagram.SaveDiagramController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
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

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("diagram.tex"));

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            String path = selectedFile.getAbsolutePath();

            if (!path.toLowerCase().endsWith(".tex")) {
                path += ".tex";
            }

            File destination = new File(path);

            if (destination.exists()) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Overwrite existing file?",
                        "Confirm Save",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                controller.execute(currentCode, path);

                JOptionPane.showMessageDialog(
                        this,
                        "Diagram saved successfully!"
                );
            }
            catch (IllegalArgumentException |
                   IllegalStateException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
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
