
package use_case.save_diagram;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DiagramTikZAssemblerTest {

    private final DiagramTikZAssembler assembler =
            new DiagramTikZAssembler();

    @Test
    void testMultipleShapes() {
        List<String> shapeCodes = List.of(
                "\\draw (0,0) -- (2,2);",
                "\\draw (1,1) circle (1cm);"
        );

        String result = assembler.assemble(shapeCodes);

        String expected =
                "\\begin{tikzpicture}\n"
                        + "\\draw (0,0) -- (2,2);\n"
                        + "\\draw (1,1) circle (1cm);\n"
                        + "\\end{tikzpicture}\n";

        assertEquals(expected, result);
    }

    @Test
    void testEmptyList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> assembler.assemble(List.of())
        );
    }

    @Test
    void testNullList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> assembler.assemble(null)
        );
    }

    @Test
    void testBlankShapeCodes() {
        List<String> shapeCodes = List.of(" ", "");

        assertThrows(
                IllegalArgumentException.class,
                () -> assembler.assemble(shapeCodes)
        );
    }

    @Test
    void testIgnoreBlankShapes() {
        List<String> shapeCodes = List.of(
                "\\draw (0,0) -- (2,2);",
                ""
        );

        String result = assembler.assemble(shapeCodes);

        assertTrue(result.contains("\\draw (0,0) -- (2,2);"));
        assertFalse(result.contains("\n\n\n"));
    }
}
