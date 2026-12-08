package use_case.save_diagram;

import java.util.List;

public class DiagramTikZAssembler {

    /**
     * Combines individual shape TikZ commands
     * into one complete TikZ picture.
     *
     * @param shapeCodes TikZ commands for individual shapes
     * @return complete TikZ picture code
     */
    public String assemble(List<String> shapeCodes) {

        if (shapeCodes == null || shapeCodes.isEmpty()) {
            throw new IllegalArgumentException(
                    "No shapes to save."
            );
        }

        StringBuilder result = new StringBuilder();

        result.append("\\begin{tikzpicture}\n");

        int count = 0;

        for (String code : shapeCodes) {
            if (code != null && !code.isBlank()) {
                result.append(code.trim());
                result.append("\n");
                count++;
            }
        }

        if (count == 0) {
            throw new IllegalArgumentException(
                    "No valid shapes to save."
            );
        }

        result.append("\\end{tikzpicture}\n");

        return result.toString();
    }
}
