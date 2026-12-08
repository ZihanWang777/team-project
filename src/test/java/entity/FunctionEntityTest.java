package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FunctionEntityTest {
    @Test
    void tokenizesDecimalsOperatorsAndNestedArguments() {
        String expression = "-2.5x+log_2(sqrt(x))+3!";
        FunctionEntity function = new FunctionEntity("plot", "solid", "#123ABC", expression, -2, 5);

        assertEquals(List.of("-", "2.5", "x", "+", "log_", "2", "(sqrt(x))", "+", "3", "!"),
                FunctionEntity.modify(function.getFunction()));
        assertEquals(-2, function.getXMin());
        assertEquals(5, function.getXMax());
        assertEquals(List.of(), FunctionEntity.modify(""));
    }

    @Test
    void rejectsAnEmptyDomain() {
        assertThrows(IllegalArgumentException.class,
                () -> new FunctionEntity("plot", "solid", "#123ABC", "x", 2, 2));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "'' | your function is invalid",
        "y | your function is invalid",
        "sin | your function is invalid",
        "sin2 | your function is invalid",
        "sqrt(()) | your function is invalid",
        "log_0(x) | your function is invalid",
        "log_1(x) | your function is invalid",
        "log_2x | your function is invalid",
        "2.0.5 | you have more than one dot in your number.",
        "x+ | you ended the function with a sign",
        "+x | you have a invalid sign.",
        "x**2 | you have two continuous signs",
        "sin(x | you don't have a right parenthesis.",
        "x) | you don't have a left parenthesis.",
        "x@2 | you have invalid input."
    })
    void rejectsInvalidExpressions(String expression, String message) {
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> new FunctionEntity("plot", "solid", "#123ABC", expression, 0, 1)).getMessage());
    }
}
