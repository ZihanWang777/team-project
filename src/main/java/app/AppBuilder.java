package app;

import data_access.DiagramFileDataAccessObject;
import interface_adapter.make_diagram.MakeDiagramPresenter;
import interface_adapter.make_diagram.MakeDiagramViewModel;
import use_case.make_diagram.MakeDiagramInteractor;
import use_case.make_diagram.MakeDiagramOutputBoundary;
import data_access.LocalDiagramFileDataAccessObject;
import use_case.save_diagram.SaveDiagramInteractor;
import interface_adapter.save_diagram.SaveDiagramController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import view.SaveDiagramView;
import view.NewShapeDialog;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryShapeDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.edit_element.EditElementController;
import interface_adapter.edit_element.EditElementPresenter;
import interface_adapter.edit_element.EditElementViewModel;
import interface_adapter.logged_in.ChangePasswordController;
import interface_adapter.logged_in.ChangePasswordPresenter;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInteractor;
import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.edit_element.EditElementInputBoundary;
import use_case.edit_element.EditElementInteractor;
import use_case.edit_element.EditElementOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;
import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXPresenter;
import use_case.LaTeXTranslation.LaTeXInteractor;
import use_case.LaTeXTranslation.LaTeXInputBoundary;
import use_case.LaTeXTranslation.LaTeXOutputBoundary;
import use_case.LaTeXTranslation.LaTeXTranslationHelpers;
import use_case.save_diagram.DiagramTikZAssembler;
import use_case.make_diagram.MakeDiagramInputBoundary;
import entity.TargetEntity;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final LaTeXViewModel latexViewModel = new LaTeXViewModel();
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // set which data access implementation to use, can be any
    // of the classes from the data_access package

    // DAO version using local file storage
    final FileUserDataAccessObject userDataAccessObject = new FileUserDataAccessObject("users.csv", userFactory);
    final InMemoryShapeDataAccessObject shapeDataAccessObject = new InMemoryShapeDataAccessObject();

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private LoggedInView loggedInView;
    private LoginView loginView;
    private EditElementViewModel editElementViewModel;
    private EditElementController editElementController;
    private MakeDiagramViewModel makeDiagramViewModel;
    private MakeDiagramInteractor makeDiagramInteractor;
    private SaveDiagramView saveDiagramView;
    private LaTeXInputBoundary latexInteractor;
    private LaTeXController latexController;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        loggedInViewModel = new LoggedInViewModel();
        loggedInView = new LoggedInView(loggedInViewModel);
        cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(viewManagerModel,
                signupViewModel, loginViewModel);
        final SignupInputBoundary userSignupInteractor = new SignupInteractor(
                userDataAccessObject, signupOutputBoundary, userFactory);

        SignupController controller = new SignupController(userSignupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary = new LoginPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                userDataAccessObject, loginOutputBoundary);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    public AppBuilder addMakeDiagramUseCase() {
        makeDiagramViewModel = new MakeDiagramViewModel();

        MakeDiagramOutputBoundary presenter =
                new MakeDiagramPresenter(makeDiagramViewModel);

        DiagramFileDataAccessObject diagramDAO =
                new DiagramFileDataAccessObject();

        makeDiagramInteractor = new MakeDiagramInteractor(
                diagramDAO,
                presenter,
                userDataAccessObject
        );

        return this;
    }

    public AppBuilder addEditElementUseCase() {
        editElementViewModel = new EditElementViewModel();

        final EditElementOutputBoundary editElementOutputBoundary =
                new EditElementPresenter(editElementViewModel);

        final EditElementInputBoundary editElementInteractor =
                new EditElementInteractor(
                        userDataAccessObject,
                        editElementOutputBoundary,
                        makeDiagramInteractor
                );

        editElementController =
                new EditElementController(editElementInteractor);

        return this;
    }


    public EditElementController getEditElementController() {
        return editElementController;
    }

    public EditElementViewModel getEditElementViewModel() {
        return editElementViewModel;
    }

    public AppBuilder addChangePasswordUseCase() {
        final ChangePasswordOutputBoundary changePasswordOutputBoundary = new ChangePasswordPresenter(loggedInViewModel);

        final ChangePasswordInputBoundary changePasswordInteractor =
                new ChangePasswordInteractor(userDataAccessObject, changePasswordOutputBoundary, userFactory);

        ChangePasswordController changePasswordController = new ChangePasswordController(changePasswordInteractor);
        loggedInView.setChangePasswordController(changePasswordController);
        return this;
    }

    /**
     * Adds the Logout Use Case to the application.
     * @return this builder
     */
    public AppBuilder addLaTeXTranslationUseCase() {
        LaTeXOutputBoundary presenter =
                new LaTeXPresenter(latexViewModel);

        latexInteractor = new LaTeXInteractor(
                presenter,
                userDataAccessObject
        );
        latexController = new LaTeXController(latexInteractor);
        loggedInView.setCreateShapeAction(() ->
                NewShapeDialog.show(loggedInView, latexController, latexViewModel));

        return this;
    }


    public AppBuilder addSaveDiagramUseCase() {
        LocalDiagramFileDataAccessObject dao =
                new LocalDiagramFileDataAccessObject();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(dao);

        SaveDiagramController controller =
                new SaveDiagramController(interactor);

        SaveDiagramView saveView =
                new SaveDiagramView(controller);

        saveView.connectToLaTeXViewModel(latexViewModel);

        saveView.setDiagramCodeSupplier(() -> {
            java.util.List<String> codes = getCurrentShapeCodes();
            return codes.isEmpty() ? "" : new DiagramTikZAssembler().assemble(codes);
        });
        DiagramFileDataAccessObject previewFiles = new DiagramFileDataAccessObject();
        saveView.setPreviewExporter(() -> {
            java.util.List<String> codes = getCurrentShapeCodes();
            if (codes.isEmpty()) {
                return null;
            }
            return () -> {
                previewFiles.regenerate(codes);
                return previewFiles.toPreview();
            };
        });

        saveView.setBackAction(() -> {
            viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });
        cardPanel.add(saveView, "saveDiagram");

        loggedInView.setOpenSaveDiagramAction(() -> {
            viewManagerModel.setState("saveDiagram");
            viewManagerModel.notifyViewChanged();
        });

        return this;
    }


    private java.util.List<String> getCurrentShapeCodes() {
        String username = userDataAccessObject.getCurrentUsername();
        entity.User user = username == null ? null : userDataAccessObject.get(username);
        if (user == null) {
            return java.util.List.of();
        }
        return user.getEntities().stream()
                .map(entity -> LaTeXTranslationHelpers.convert(entity).getLatexCode())
                .toList();
    }

    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary = new LogoutPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        loggedInView.setLogoutController(logoutController);
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("User Login Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }


}
