package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * The View for the Signup Use Case.
 */
public class SignupView extends JPanel implements SignupViewModelListener {

    private final SignupViewModel signupViewModel;
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
    private SignupController signupController = null;

    private final JButton signUp;
    private final JButton toLogin;

    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        signupViewModel.addListener(this);

        final JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        JLabel passwordLabel = new JLabel("Password");
        JLabel repeatPasswordLabel = new JLabel("Confirm password");

        Font labelFont = new Font("SansSerif", Font.PLAIN, 14);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 15);

        for (JLabel label : new JLabel[]{
                usernameLabel, passwordLabel, repeatPasswordLabel
        }) {
            label.setFont(labelFont);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        for (JTextField field : new JTextField[]{
                usernameInputField, passwordInputField, repeatPasswordInputField
        }) {
            field.setFont(fieldFont);
            field.setPreferredSize(new Dimension(310, 40));
            field.setMaximumSize(new Dimension(310, 40));
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 219, 233)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }


        final JPanel buttons = new JPanel();
        toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
        buttons.add(toLogin);
        signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        buttons.add(signUp);

        signUp.addActionListener(
                // This creates an anonymous subclass of ActionListener and instantiates it.
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(signUp)) {
                            final SignupState currentState = signupViewModel.getState();

                            signupController.execute(
                                    currentState.getUsername(),
                                    currentState.getPassword(),
                                    currentState.getRepeatPassword()
                            );
                        }
                    }
                }
        );

        toLogin.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        signupController.switchToLoginView();
                    }
                }
        );

        addUsernameListener();
        addPasswordListener();
        addRepeatPasswordListener();

        setLayout(new GridLayout(1, 2));
        setPreferredSize(new Dimension(900, 520));

// LEFT: TikZ-Maker branding
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(19, 32, 55));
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

        // RIGHT: Signup form
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(248, 250, 253));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(310, 465));

        title.setText("Create your account");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Start designing beautiful diagrams."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110, 120, 135));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Apply consistent input styles
        styleField(usernameInputField);
        styleField(passwordInputField);
        styleField(repeatPasswordInputField);

        // Style Create Account button
        signUp.setText("Create Account");
        signUp.setBackground(new Color(51, 105, 209));
        signUp.setForeground(Color.WHITE);
        signUp.setOpaque(true);
        signUp.setBorderPainted(false);
        signUp.setFocusPainted(false);
        signUp.setFont(new Font("SansSerif", Font.BOLD, 15));
        signUp.setMaximumSize(new Dimension(310, 42));
        signUp.setPreferredSize(new Dimension(310, 42));
        signUp.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Style Sign In link
        toLogin.setText("Already have an account? Sign In");
        toLogin.setForeground(new Color(51, 105, 209));
        toLogin.setFont(new Font("SansSerif", Font.PLAIN, 13));
        toLogin.setBorderPainted(false);
        toLogin.setContentAreaFilled(false);
        toLogin.setFocusPainted(false);
        toLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(7));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(22));

        form.add(usernameLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameInputField);
        form.add(Box.createVerticalStrut(13));

        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordInputField);
        form.add(Box.createVerticalStrut(13));

        form.add(repeatPasswordLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(repeatPasswordInputField);
        form.add(Box.createVerticalStrut(21));

        form.add(signUp);
        form.add(Box.createVerticalStrut(10));

        form.add(Box.createVerticalStrut(12));
        form.add(toLogin);

        rightPanel.add(form);
        add(rightPanel);

    }

    /**
     * Applies consistent input styling.
     */
    private void styleField(JTextField field) {
        Dimension fieldSize = new Dimension(310, 40);

        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setPreferredSize(fieldSize);
        field.setMaximumSize(fieldSize);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBackground(Color.WHITE);

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 219, 233)
                ),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    private void addUsernameListener() {
        usernameInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                signupViewModel.setState(currentState);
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

    private void addPasswordListener() {
        passwordInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                signupViewModel.setState(currentState);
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

    private void addRepeatPasswordListener() {
        repeatPasswordInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setRepeatPassword(new String(repeatPasswordInputField.getPassword()));
                signupViewModel.setState(currentState);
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

    @Override
    public void stateChanged() {
        if (signupViewModel.getState().getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, signupViewModel.getState().getUsernameError());
        }
    }

    public void setSignupController(SignupController controller) {
        this.signupController = controller;
    }
}
