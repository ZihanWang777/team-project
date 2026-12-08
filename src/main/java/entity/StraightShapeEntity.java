package entity;

import java.util.*;

import static java.lang.Math.abs;

/*
one type of target entity: shape. Contains a unique parameter <edges> that records the coordinate
pairs of all edges
 */
public class StraightShapeEntity extends TargetEntity{
    private ArrayList<CoordinatePair> edges;
    private Style style;

    public StraightShapeEntity(String name, String solid, String color,
                               String fillColor, ArrayList<CoordinatePair> cps) {
        super(name, solid, color, fillColor);
        // first stop the sides from crossing, then check the order that will actually be drawn
        ArrayList<CoordinatePair> ordered = untangle(cps);
        if (isShapeLegal(ordered)) {
            this.edges = ordered;
        }
        else {
            throw new IllegalArgumentException("your StraightShape is invalid.");
        }
    }

    // the helper of the constructor carrying out whether a shape's coordinate pairs legal
    private boolean isShapeLegal(ArrayList<CoordinatePair> cps) {
        //As a straight shape, you can't have same points
        if (new HashSet<>(cps).size() != cps.size()) {
            throw new IllegalArgumentException("two of your points are the same");
        }
        //As a straight shape, you cant have less than 3 edge points.
        if (cps.size() < 3) {
            throw new IllegalArgumentException("you have less than three points");
        }
        //As a straight shape, you can't have 3 neighbor points on the same line.
        //this check 1-2-3, 2-3-4, 3-4-1, 4-1-2 all edges.
        int n = cps.size();
        for (int i = 0; i < n; i++) {
            if (shootALine(cps.get(i), cps.get((i + 1) % n), cps.get((i + 2) % n))) {
                throw new IllegalArgumentException("you have three points on a line");
            }
        }
        return true;
    }

    // helper method of isShapeLegal, return whether the line formed by Coordinate <a> and <b>
    // will reach Coordinate <c>
    private boolean shootALine(CoordinatePair a, CoordinatePair b, CoordinatePair c) {
        double xA = a.getXAxis();
        double yA = a.getYAxis();
        double xB = b.getXAxis();
        double yB = b.getYAxis();
        double xC = c.getXAxis();
        double yC = c.getYAxis();
        // form the line by solving y = ax+b via Coordinate Pair a and b
        if (xA != xB) {
            double slope = (yB - yA) / (xB - xA);
            double yAxisPoint = yB - (slope * xB);
            // put in c's x-axis value to see if the y value of the line match the actual c y-axis value
            return (abs(slope * xC + yAxisPoint - yC) < 0.000000001);
        }
        else {
            return xC == xA;
        }
    }

    // helper of the constructor: if two sides of the shape cross each other, reorder the points until none do.
    // A shape whose sides don't cross keeps the user's order exactly.
    // Each fix turns two crossing sides A-B and C-D into A-C and B-D by reversing the points between them.
    // That always makes the outline shorter, so it can't go on forever (the round limit is just a safety net).
    private static ArrayList<CoordinatePair> untangle(ArrayList<CoordinatePair> cps) {
        ArrayList<CoordinatePair> points = new ArrayList<>(cps);
        int n = points.size();
        boolean fixedOne = true;
        int rounds = 0;
        while (fixedOne && rounds < n * n * n) {
            fixedOne = false;
            rounds++;
            // side i goes from point i to point i+1; the last side goes from point n-1 back to point 0
            for (int i = 0; i < n; i++) {
                for (int j = i + 2; j < n; j++) {
                    if (i == 0 && j == n - 1) {
                        continue; // the first and the last side share point 0, they can't cross
                    }
                    if (sidesCross(points.get(i), points.get(i + 1), points.get(j), points.get((j + 1) % n))) {
                        Collections.reverse(points.subList(i + 1, j + 1));
                        fixedOne = true;
                    }
                }
            }
        }
        return points;
    }

    // helper of untangle: whether side a-b and side c-d cross, i.e. each side has the other's two ends
    // on opposite sides of it. Sides that only touch (an end lying exactly on the other side) don't count.
    private static boolean sidesCross(CoordinatePair a, CoordinatePair b, CoordinatePair c, CoordinatePair d) {
        return turn(a, b, c) * turn(a, b, d) < 0 && turn(c, d, a) * turn(c, d, b) < 0;
    }

    // helper of sidesCross: going a -> b -> c, positive if it turns left, negative if it turns right,
    // 0 if the three points are on one line
    private static double turn(CoordinatePair a, CoordinatePair b, CoordinatePair c) {
        return (b.getXAxis() - a.getXAxis()) * (c.getYAxis() - a.getYAxis())
                - (b.getYAxis() - a.getYAxis()) * (c.getXAxis() - a.getXAxis());
    }

    public ArrayList<CoordinatePair> getEdges() {
        return edges;
    }
}
