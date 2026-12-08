package use_case.LaTeXTranslation;

import entity.User;

/**
 * What the LaTeX use case needs from the user store:
 * the signed-in user, so each new shape can be kept in their list.
 */
public interface LaTeXUserDataAccessInterface {
    User get(String username);

    String getCurrentUsername();
}
