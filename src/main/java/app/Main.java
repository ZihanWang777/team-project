package app;

import javax.swing.*;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        // Swing's own pop-ups (colour chooser, OK/Cancel) follow the computer's language;
        // set English before any window is made so the whole app is in English.
        Locale.setDefault(Locale.ENGLISH);

        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addBaseView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addChangePasswordUseCase()
                .addLogoutUseCase()
                .addMakeDiagramUseCase()       // before LaTeX translation and Save: both use it
                .addLaTeXTranslationUseCase()
                .addSaveDiagramUseCase()
                .addEditElementUseCase()
                .build();


        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
