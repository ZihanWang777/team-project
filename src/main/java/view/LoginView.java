package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import interface_adapter.login.LoginViewModelListener;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * The View for when the user is logging into the program.
 */
public class LoginView extends JPanel implements ActionListener, LoginViewModelListener {
    private static final Color NAVY = new Color(19, 32, 55);
    private static final Color BLUE = new Color(51, 105, 209);
    private static final Color LIGHT = new Color(248, 250, 253);

    private final LoginViewModel loginViewModel;

    private final JTextField usernameInputField = new JTextField(15);
    private final JLabel loginErrorField = new JLabel();

    private final JPasswordField passwordInputField = new JPasswordField(15);

    private final JButton logIn;
    private final JButton cancel;
    private LoginController loginController = null;

    public LoginView(LoginViewModel loginViewModel) {

        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);


        setLayout(new GridLayout(1, 2));
        setPreferredSize(new Dimension(900, 520));

        // LEFT: TikZ-Maker branding
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(NAVY);
        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(60, 45, 45, 45)
        );

        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("TikZ-Maker");
        brand.setFont(new Font("SansSerif", Font.BOLD, 29));
        brand.setForeground(new Color(130, 181, 255));

        JLabel headline = new JLabel(
                "<html>Create diagrams,<br>simply.</html>"
        );
        headline.setFont(new Font("SansSerif", Font.BOLD, 32));
        headline.setForeground(Color.WHITE);

        JLabel description = new JLabel(
                "<html>Design visually.<br>Export beautiful TikZ code.</html>"
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 16));
        description.setForeground(new Color(185, 199, 222));

        branding.add(Box.createVerticalStrut(70));

        branding.add(brand);
        branding.add(Box.createVerticalStrut(25));
        branding.add(headline);
        branding.add(Box.createVerticalStrut(20));
        branding.add(description);

        leftPanel.add(branding, BorderLayout.NORTH);
        add(leftPanel);

        // RIGHT: Login form
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(LIGHT);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(310, 340));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Sign in to your workspace");
        subtitle.setForeground(new Color(110, 120, 135));

        usernameInputField.setMaximumSize(new Dimension(310, 42));
        passwordInputField.setMaximumSize(new Dimension(310, 42));

        JLabel usernameLabel = new JLabel("Username");
        JLabel passwordLabel = new JLabel("Password");

        logIn = new JButton("Sign In");
        logIn.setBackground(BLUE);
        logIn.setForeground(Color.WHITE);
        logIn.setOpaque(true);
        logIn.setBorderPainted(false);
        logIn.setFocusPainted(false);
        logIn.setMaximumSize(new Dimension(310, 42));

        cancel = new JButton("Cancel");

        loginErrorField.setForeground(new Color(200, 52, 52));

        form.add(welcome);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(28));

        form.add(usernameLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(usernameInputField);
        form.add(Box.createVerticalStrut(18));

        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(passwordInputField);
        form.add(Box.createVerticalStrut(10));
        form.add(loginErrorField);
        form.add(Box.createVerticalStrut(16));
        form.add(logIn);

        form.add(Box.createVerticalStrut(12));

        cancel.setBackground(new Color(235, 239, 245));
        cancel.setForeground(new Color(65, 75, 90));
        cancel.setOpaque(true);
        cancel.setBorderPainted(false);
        cancel.setFocusPainted(false);
        cancel.setMaximumSize(new Dimension(310, 42));
        cancel.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(cancel);

        rightPanel.add(form);
        add(rightPanel);

        logIn.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(logIn)) {
                            final LoginState currentState = loginViewModel.getState();

                            loginController.execute(
                                    currentState.getUsername(),
                                    currentState.getPassword()
                            );
                        }
                    }
                }
        );

        cancel.addActionListener(this);

        usernameInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                loginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
            }
        });

        passwordInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                loginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
            }
        });

    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    @Override
    public void actionPerformed(ActionEvent evt) {
        if (evt.getSource() == cancel) {
            loginController.switchToSignupView();
        }
    }

    @Override
    public void stateChanged() {
        setFields(loginViewModel.getState());
        loginErrorField.setText(loginViewModel.getState().getLoginError());
    }

    private void setFields(LoginState state) {
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
}
