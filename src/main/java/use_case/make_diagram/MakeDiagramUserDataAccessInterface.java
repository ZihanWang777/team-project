package use_case.make_diagram;

import entity.User;

public interface MakeDiagramUserDataAccessInterface {
    User get(String username);
    String getCurrentUsername();
}
