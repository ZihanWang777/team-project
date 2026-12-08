package use_case.change_password;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChangePasswordInteractorTest {
    private final InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final ChangePasswordInteractor interactor =
            new ChangePasswordInteractor(users, presenter, new UserFactory());

    @BeforeEach
    void addUser() {
        users.save(new User("ada", "old-password"));
    }

    @Test
    void updatesTheStoredPasswordAndReportsTheUsername() {
        interactor.execute(new ChangePasswordInputData("new-password", "ada"));

        assertEquals("new-password", users.get("ada").getPassword());
        assertEquals("ada", presenter.success.getUsername());
        assertNull(presenter.error);
    }

    @Test
    void rejectsAnEmptyPasswordAndPreservesTheExistingUser() {
        User original = users.get("ada");
        interactor.execute(new ChangePasswordInputData("", "ada"));

        assertSame(original, users.get("ada"));
        assertEquals("New password cannot be empty", presenter.error);
        assertNull(presenter.success);
    }

    private static class RecordingPresenter implements ChangePasswordOutputBoundary {
        private ChangePasswordOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(ChangePasswordOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
