package view;

import data_access.LocalDiagramFileDataAccessObject;
import interface_adapter.save_diagram.SaveDiagramController;
import use_case.save_diagram.SaveDiagramInteractor;

import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import interface_adapter.LaTeXTranslation.LaTeXPresenter;
import use_case.LaTeXTranslation.LaTeXOutputData;

import javax.swing.*;

public class SaveDiagramDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LocalDiagramFileDataAccessObject dao =
                    new LocalDiagramFileDataAccessObject();

            SaveDiagramInteractor interactor =
                    new SaveDiagramInteractor(dao);

            SaveDiagramController controller =
                    new SaveDiagramController(interactor);

            SaveDiagramView saveView =
                    new SaveDiagramView(controller);

            LaTeXViewModel viewModel =
                    new LaTeXViewModel();

            saveView.connectToLaTeXViewModel(viewModel);

            LaTeXPresenter presenter =
                    new LaTeXPresenter(viewModel);

            presenter.prepareSuccessView(
                    new LaTeXOutputData(
                            "\\begin{tikzpicture}\n"
                                    + "\\draw[blue, ->] (0,0) -- (4,3);\n"
                                    + "\\end{tikzpicture}\n"
                    )
            );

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
