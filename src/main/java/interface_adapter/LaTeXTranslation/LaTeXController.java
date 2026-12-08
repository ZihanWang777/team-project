
package interface_adapter.LaTeXTranslation;

import use_case.LaTeXTranslation.CurveShapeInputData;
import use_case.LaTeXTranslation.FunctionInputData;
import use_case.LaTeXTranslation.LaTeXInputBoundary;
import use_case.LaTeXTranslation.LineInputData;
import use_case.LaTeXTranslation.StraightShapeInputData;

import java.util.ArrayList;
import java.util.List;

public class LaTeXController {

    private final LaTeXInputBoundary interactor;

    public LaTeXController(LaTeXInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Converts raw user input into the appropriate
     * LaTeXInputData and passes it to the interactor.
     */
    public void createShape(
            String shapeType,
            List<String[]> points,
            List<String> numbers,
            String equation,
            String fillColor,
            String lineColor,
            boolean dashed,
            String name) {

        String solid = dashed ? "dashed" : "solid";

        String color = normalizeColor(lineColor, "#000000");
        String fill = normalizeColor(fillColor, null);

        switch (shapeType) {

            case "Curve":
                requireCount(points, 1, "Curve needs an origin.");
                requireNumbers(numbers, 3, "Curve needs three parameters.");

                CurveShapeInputData curveInput =
                        new CurveShapeInputData(
                                name,
                                solid,
                                color,
                                fill,
                                formatPoint(points.get(0)),
                                numbers.get(0),
                                numbers.get(1),
                                numbers.get(2)
                        );

                interactor.execute(curveInput);
                break;

            case "Function":
                requireNumbers(numbers, 2,
                        "Function needs xMin and xMax.");

                FunctionInputData functionInput =
                        new FunctionInputData(
                                name,
                                solid,
                                color,
                                equation,
                                numbers.get(0),
                                numbers.get(1)
                        );

                interactor.execute(functionInput);
                break;

            case "Line":
                requireCount(points, 2,
                        "Line needs two endpoints.");

                List<String> endPoints = new ArrayList<>();
                endPoints.add(formatPoint(points.get(0)));
                endPoints.add(formatPoint(points.get(1)));

                // anything after the two end points is a control point (0 to 2)
                List<String> midPoints = new ArrayList<>();
                for (int i = 2; i < points.size(); i++) {
                    midPoints.add(formatPoint(points.get(i)));
                }

                LineInputData lineInput =
                        new LineInputData(
                                name,
                                solid,
                                color,
                                endPoints,
                                midPoints
                        );

                interactor.execute(lineInput);
                break;

            case "Straight":
                requireCount(points, 3,
                        "Straight shape needs at least three points.");

                List<String> shapePoints = new ArrayList<>();

                for (String[] point : points) {
                    if (isEmptyPoint(point)) {
                        continue;
                    }
                    shapePoints.add(formatPoint(point));
                }

                if (shapePoints.size() < 3) {
                    throw new IllegalArgumentException(
                            "Straight shape needs at least three points.");
                }

                StraightShapeInputData straightInput =
                        new StraightShapeInputData(
                                name,
                                solid,
                                color,
                                fill,
                                shapePoints
                        );

                interactor.execute(straightInput);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown shape type: " + shapeType);
        }
    }

    /**
     * Converts two text fields into a coordinate string.
     */
    private String formatPoint(String[] point) {
        if (point == null || point.length != 2
                || point[0] == null || point[1] == null
                || point[0].isBlank() || point[1].isBlank()) {
            throw new IllegalArgumentException(
                    "Both x and y coordinates are required.");
        }

        double x = Double.parseDouble(point[0].trim());
        double y = Double.parseDouble(point[1].trim());

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException(
                    "Coordinates must be finite numbers.");
        }

        return "(" + x + "," + y + ")";
    }

    /**
     * Converts a colour into #RRGGBB format.
     */
    private String normalizeColor(String color, String defaultColor) {
        if (color == null || color.isBlank()) {
            return defaultColor;
        }

        String result = color.trim();

        if (!result.startsWith("#")) {
            result = "#" + result;
        }

        if (!result.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException(
                    "Colour must be a 6-digit hex code.");
        }

        return result;
    }

    private boolean isEmptyPoint(String[] point) {
        return point == null
                || point.length != 2
                || ((point[0] == null || point[0].isBlank())
                && (point[1] == null || point[1].isBlank()));
    }

    private void requireCount(
            List<String[]> points,
            int count,
            String message) {

        if (points == null || points.size() < count) {
            throw new IllegalArgumentException(message);
        }
    }

    private void requireNumbers(
            List<String> numbers,
            int count,
            String message) {

        if (numbers == null || numbers.size() < count) {
            throw new IllegalArgumentException(message);
        }
    }
}
