package view;

import data_access.LocalDiagramFileDataAccessObject;
import interface_adapter.save_diagram.SaveDiagramController;
import use_case.save_diagram.SaveDiagramInteractor;

import javax.swing.*;

public class SaveDiagramDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Connect the Clean Architecture classes
            LocalDiagramFileDataAccessObject dao =
                    new LocalDiagramFileDataAccessObject();

            SaveDiagramInteractor interactor =
                    new SaveDiagramInteractor(dao);

            SaveDiagramController controller =
                    new SaveDiagramController(interactor);

            // Create the Save View
            SaveDiagramView saveView =
                    new SaveDiagramView(controller);

            // Example TikZ code for testing
            saveView.setLatexCode(
                    "\\begin{tikzpicture}\n"
                            + "\\draw[red, ->] (0,0) -- (3,2);\n"
                            + "\\end{tikzpicture}\n"
            );

            // Create the window
            JFrame frame = new JFrame("TikZ Save Demo");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE
            );

            frame.add(saveView);
            frame.setSize(400, 150);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
