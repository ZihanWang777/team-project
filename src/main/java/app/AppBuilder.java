package app;

import data_access.LocalDiagramFileDataAccessObject;
import use_case.save_diagram.SaveDiagramInteractor;
import interface_adapter.save_diagram.SaveDiagramController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import view.SaveDiagramView;
import view.BasePanel;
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
import interface_adapter.LaTeXTranslation.LaTeXController;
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
import entity.User;
import entity.TargetEntity;
import use_case.LaTeXTranslation.LaTeXTranslationHelpers;
import use_case.save_diagram.DiagramTikZAssembler;
import java.util.stream.Collectors;


import javax.swing.*;
import java.awt.*;
import interface_adapter.LaTeXTranslation.LaTeXPresenter;
import use_case.LaTeXTranslation.LaTeXInteractor;
import use_case.LaTeXTranslation.LaTeXInputBoundary;
import use_case.LaTeXTranslation.LaTeXOutputBoundary;

public class AppBuilder {
    private final LaTeXViewModel latexViewModel = new LaTeXViewModel();
    private LaTeXInputBoundary latexInteractor;
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private SaveDiagramView saveDiagramView;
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

    public AppBuilder addEditElementUseCase() {
        editElementViewModel = new EditElementViewModel();
        final EditElementOutputBoundary editElementOutputBoundary =
                new EditElementPresenter(editElementViewModel);
        final EditElementInputBoundary editElementInteractor =
                new EditElementInteractor(shapeDataAccessObject, editElementOutputBoundary);
        editElementController = new EditElementController(editElementInteractor);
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

        latexInteractor = new LaTeXInteractor(presenter);
        latexController = new LaTeXController(latexInteractor);

        return this;
    }

    public AppBuilder addSaveDiagramUseCase() {
        LocalDiagramFileDataAccessObject dao =
                new LocalDiagramFileDataAccessObject();

        SaveDiagramInteractor interactor =
                new SaveDiagramInteractor(dao);

        SaveDiagramController controller =
                new SaveDiagramController(interactor);

        saveDiagramView = new SaveDiagramView(controller);

        saveDiagramView.connectToLaTeXViewModel(latexViewModel);


        DiagramTikZAssembler assembler = new DiagramTikZAssembler();

        saveDiagramView.setDiagramCodeSupplier(() -> {
            String username = userDataAccessObject.getCurrentUsername();

            if (username == null) {
                return "";
            }

            User currentUser = userDataAccessObject.get(username);

            if (currentUser == null || currentUser.getEntities().isEmpty()) {
                return "";
            }

            java.util.List<String> shapeCodes = currentUser.getEntities()
                    .stream()
                    .map(LaTeXTranslationHelpers::convert)
                    .map(output -> output.getLatexCode())
                    .collect(Collectors.toList());

            return assembler.assemble(shapeCodes);
        });

        return this;
    }

    public JFrame buildTikZMaker() {
        if (saveDiagramView == null) {
            throw new IllegalStateException(
                    "Save Diagram use case must be added first."
            );
        }

        BasePanel basePanel = new BasePanel();

        basePanel.setSaveControls(saveDiagramView);
        basePanel.setLaTeXController(latexController);

        return basePanel;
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

        viewManagerModel.addListener(() -> {
            if (LoggedInViewModel.VIEW_NAME.equals(
                    viewManagerModel.getCurrentViewName())) {

                JFrame tikzMaker = buildTikZMaker();
                tikzMaker.setVisible(true);

                application.dispose();
            }
        });


        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }


}
