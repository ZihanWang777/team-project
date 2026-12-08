package use_case.LaTeXTranslation;

import entity.TargetEntity;
import entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import use_case.make_diagram.MakeDiagramUserDataAccessInterface;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LaTeXInteractorTest {
    private static final String COLOR = "#123ABC";
    private static final List<String> ENDPOINTS = List.of("(0,0)", "(3,4)");
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final LaTeXInputBoundary interactor = new LaTeXInteractor(presenter);

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "2.5x+pi-e | 2.5*(\\x)+pi-e",
        "log_2(x) | (ln((\\x))/ln(2))",
        "csc(x)+sin(x) | cosec(deg((\\x)))+sin(deg((\\x)))",
        "arccsc(x) | rad(asin(1/((\\x))))",
        "arcsec(x) | rad(acos(1/((\\x))))",
        "arccot(x) | rad(atan(1/((\\x))))",
        "arctan(x) | rad(atan((\\x)))",
        "sqrt((x+1)) | sqrt(((\\x)+1))"
    })
    void convertsExpressionsToTikz(String expression, String translated) {
        interactor.execute(function(expression));

        assertEquals("\\draw[color={rgb,255:red,18;green,58;blue,188}, solid, "
                + "domain=-1.0:1.0, samples=20, smooth, variable=\\x]plot ({\\x}, {"
                + translated + "});", presenter.code);
        assertNull(presenter.error);
    }

    @Test
    void convertsAFilledPolygonAndARotatedEllipse() {
        interactor.execute(new StraightShapeInputData("triangle", "dashed", COLOR, "#FFFFFF",
                List.of("(0,0)", "(2,0)", "(0,2)")));
        assertEquals("\\draw[color={rgb,255:red,18;green,58;blue,188}, "
                + "fill={rgb,255:red,255;green,255;blue,255}, dashed] "
                + "(0.0,0.0) -- (2.0,0.0) -- (0.0,2.0) --   cycle;", presenter.code);

        interactor.execute(new CurveShapeInputData("ellipse", "solid", COLOR, null,
                "(-1,2)", "3", "4", "45"));
        assertEquals("\\draw[color={rgb,255:red,18;green,58;blue,188}, solid] "
                + "(-1.0,2.0) ellipse [x radius=3.0, y radius=4.0, rotate=45.0];", presenter.code);
    }

    @Test
    void drawsStraightQuadraticAndCubicLines() {
        assertLine(List.of(), "(0.0,0.0) -- (3.0,4.0);");
        assertLine(List.of("(1,2)"), "(0.0,0.0) .. controls (1.0,2.0) .. (3.0,4.0);");
        assertLine(List.of("(1,2)", "(2,3)"),
                "(0.0,0.0) .. controls (1.0,2.0) and (2.0,3.0) .. (3.0,4.0);");
    }

    private void assertLine(List<String> controlPoints, String drawing) {
        interactor.execute(new LineInputData("line", "solid", COLOR, ENDPOINTS, controlPoints));
        assertEquals("\\draw[color={rgb,255:red,18;green,58;blue,188}, solid] " + drawing, presenter.code);
    }

    @ParameterizedTest
    @MethodSource("invalidInputs")
    void reportsInvalidInputWithoutAddingAnEntity(LaTeXInputData input) {
        User user = new User("ada", "password");
        LaTeXInputBoundary authenticated = new LaTeXInteractor(presenter, currentUser("ada", user));

        authenticated.execute(input);

        assertNotNull(presenter.error);
        assertNull(presenter.code);
        assertTrue(user.getEntities().isEmpty());
    }

    private static Stream<LaTeXInputData> invalidInputs() {
        return Stream.of(function("sin"),
                new StraightShapeInputData("polygon", "solid", COLOR, null, List.of("(0,0)")),
                new CurveShapeInputData("ellipse", "solid", COLOR, null, "(0,0)", "0", "1", "0"),
                new LineInputData("line", "solid", COLOR, List.of("(0,0)"), List.of()));
    }

    @Test
    void storesTranslatedEntitiesForTheCurrentUser() {
        User user = new User("ada", "password");
        LaTeXInputBoundary authenticated = new LaTeXInteractor(presenter, currentUser("ada", user));

        authenticated.execute(function("x"));

        assertEquals(1, user.getEntities().size());
        assertEquals("plot", user.getEntities().get(0).getStyle().getName());
        assertNotNull(presenter.code);
    }

    @Test
    void translatesWhenNoUserIsLoggedInOrTheUserIsMissing() {
        LaTeXInputBoundary loggedOut = new LaTeXInteractor(presenter, currentUser(null, null));
        LaTeXInputBoundary missingUser = new LaTeXInteractor(presenter, currentUser("ada", null));

        loggedOut.execute(function("x"));
        String code = presenter.code;
        assertNotNull(code);
        missingUser.execute(function("x"));
        assertEquals(code, presenter.code);
    }

    @Test
    void rejectsUnsupportedInputAndEntityTypes() {
        LaTeXInputData unsupported = new LaTeXInputData("other", "solid", COLOR, null) { };
        TargetEntity entity = new TargetEntity("other", "solid", COLOR, null) { };

        assertThrows(IllegalArgumentException.class, () -> interactor.execute(unsupported));
        assertThrows(IllegalArgumentException.class, () -> LaTeXTranslationHelpers.convert(entity));
    }

    private static FunctionInputData function(String expression) {
        return new FunctionInputData("plot", "solid", COLOR, expression, "-1", "1");
    }

    private MakeDiagramUserDataAccessInterface currentUser(String currentUsername, User user) {
        return new MakeDiagramUserDataAccessInterface() {
            @Override
            public User get(String username) {
                assertNotNull(currentUsername);
                assertEquals(currentUsername, username);
                return user;
            }

            @Override
            public String getCurrentUsername() {
                return currentUsername;
            }
        };
    }

    private static class RecordingPresenter implements LaTeXOutputBoundary {
        private String code;
        private String error;

        @Override
        public void prepareSuccessView(LaTeXOutputData data) {
            code = data.getLatexCode();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
