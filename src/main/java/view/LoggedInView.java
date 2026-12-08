package view;

import interface_adapter.logged_in.ChangePasswordController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * The View for when the user is logged into the program.
 */
public class LoggedInView extends JPanel implements LoggedInViewModelListener {

    private static final Color MUTED = new Color(110, 120, 135);
    private static final Color ERROR = new Color(200, 52, 52);

    private final LoggedInViewModel loggedInViewModel;
    private final JLabel username = new JLabel();
    private final JLabel passwordStatus = new JLabel(" ");
    private final JPasswordField passwordInputField = new JPasswordField(15);

    private ChangePasswordController changePasswordController;
    private LogoutController logoutController;
    private Runnable openEditorAction;

    public LoggedInView(LoggedInViewModel loggedInViewModel) {
        super(new GridLayout(1, 2));
        this.loggedInViewModel = loggedInViewModel;
        loggedInViewModel.addListener(this);
        add(AccountPageStyle.createBrandPanel());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(AccountPageStyle.LIGHT);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        JLabel title = new JLabel("Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(AccountPageStyle.NAVY);
        JLabel accountLabel = new JLabel("Signed in as");
        accountLabel.setForeground(MUTED);
        username.setFont(username.getFont().deriveFont(Font.BOLD, 16f));
        username.setForeground(AccountPageStyle.NAVY);

        passwordInputField.setPreferredSize(new Dimension(310, 40));
        passwordInputField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordInputField.setBackground(Color.WHITE);
        passwordInputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 219, 233)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JButton changePassword = new JButton("Change Password");
        styleButton(changePassword, AccountPageStyle.BLUE, Color.WHITE);
        changePassword.addActionListener(event -> changePassword());
        passwordInputField.addActionListener(event -> changePassword.doClick());
        JLabel passwordLabel = new JLabel("New password");
        passwordLabel.setForeground(AccountPageStyle.NAVY);
        passwordLabel.setLabelFor(passwordInputField);

        JButton back = new JButton("Back to Editor");
        back.addActionListener(event -> {
            if (openEditorAction != null) {
                openEditorAction.run();
            }
        });
        JButton logout = new JButton("Log Out");
        Color secondaryBackground = new Color(235, 239, 245);
        Color secondaryText = new Color(65, 75, 90);
        styleButton(back, secondaryBackground, secondaryText);
        styleButton(logout, secondaryBackground, secondaryText);
        logout.addActionListener(event -> {
            if (logoutController != null) {
                logoutController.execute();
            }
        });

        JPanel navigation = new JPanel(new GridLayout(1, 2, 12, 0));
        navigation.setOpaque(false);
        navigation.add(back);
        navigation.add(logout);

        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = GridBagConstraints.RELATIVE;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(0, 0, 16, 0);
        form.add(title, row);
        row.insets.bottom = 3;
        form.add(accountLabel, row);
        row.insets.bottom = 22;
        form.add(username, row);
        row.insets.bottom = 5;
        form.add(passwordLabel, row);
        row.insets.bottom = 8;
        form.add(passwordInputField, row);
        form.add(changePassword, row);
        row.insets.bottom = 18;
        form.add(passwordStatus, row);
        row.insets.bottom = 0;
        form.add(navigation, row);

        GridBagConstraints center = new GridBagConstraints();
        center.insets = new Insets(20, 24, 20, 24);
        formPanel.add(form, center);
        add(formPanel);
        stateChanged();
    }

    private static void styleButton(JButton button, Color background, Color text) {
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(background);
        button.setForeground(text);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, 42));
    }

    private void changePassword() {
        if (changePasswordController == null) {
            return;
        }
        char[] password = passwordInputField.getPassword();
        try {
            if (password.length == 0) {
                passwordStatus.setForeground(ERROR);
                passwordStatus.setText("Enter a new password.");
                passwordInputField.requestFocusInWindow();
                return;
            }
            changePasswordController.execute(loggedInViewModel.getState().getUsername(), new String(password));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public void setOpenEditorAction(Runnable action) {
        this.openEditorAction = action;
    }

    public void setChangePasswordController(ChangePasswordController changePasswordController) {
        this.changePasswordController = changePasswordController;
    }

    public void setLogoutController(LogoutController logoutController) {
        this.logoutController = logoutController;
    }

    /**
     * The logged-in state was updated.
     */
    @Override
    public void stateChanged() {
        LoggedInState state = loggedInViewModel.getState();
        username.setText(state.getUsername());
        if (state.getUsername().isEmpty()) {
            passwordInputField.setText("");
            passwordStatus.setText(" ");
        }
    }

    /**
     * A password change attempt occurred.
     */
    @Override
    public void passwordChanged() {
        LoggedInState state = loggedInViewModel.getState();
        if (state.getPasswordError() == null) {
            passwordInputField.setText("");
            passwordStatus.setForeground(new Color(27, 107, 68));
            passwordStatus.setText("Password updated.");
        } else {
            passwordStatus.setForeground(ERROR);
            passwordStatus.setText(state.getPasswordError());
        }
    }
}
