package use_case.LaTeXTranslation;

import entity.*;
import use_case.make_diagram.MakeDiagramUserDataAccessInterface;

import use_case.make_diagram.MakeDiagramInputBoundary;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static use_case.LaTeXTranslation.LaTeXTranslationHelpers.*;

public class LaTeXInteractor implements LaTeXInputBoundary{
    private final LaTeXOutputBoundary presenter;
    private final MakeDiagramUserDataAccessInterface userDB;
    private final MakeDiagramInputBoundary makeDiagram;

    @Override
    public void execute(LaTeXInputData e) {
        if (e instanceof FunctionInputData) {
            execute((FunctionInputData) e);
        }
        else if (e instanceof StraightShapeInputData) {
            execute((StraightShapeInputData) e);
        }
        else if (e instanceof CurveShapeInputData) {
            execute((CurveShapeInputData) e);
        }
        else if (e instanceof LineInputData) {
            execute((LineInputData) e);
        }
        else {
            throw new IllegalArgumentException("unknown entity type");
        }
    }

    public void execute(FunctionInputData fi) {
        try {
            FunctionEntity f = new FunctionEntity(fi.getName(), fi.getSolid(), fi.getColor(), fi.getFunction(),
                    fi.getXMin(), fi.getXMax());
            LaTeXOutputData code = convert(f);
            addToCurrentUser(f);
            presenter.prepareSuccessView(code);
        }
        catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }

    public void execute(StraightShapeInputData si) {
        try {
            ArrayList<CoordinatePair> cps = new ArrayList<>();
            for (String point : si.getPoints()) {
                CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                        Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
                cps.add(cp);
            }
            StraightShapeEntity s = new StraightShapeEntity(si.getName(), si.getSolid(), si.getColor(),
                    si.getFillColor(), cps);
            LaTeXOutputData code = convert(s);
            addToCurrentUser(s);
            presenter.prepareSuccessView(code);
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }

    public void execute(CurveShapeInputData ci) {
        try {
            String point = ci.getOrigin();
            CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                    Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
            CurveShapeEntity c = new CurveShapeEntity(ci.getName(), ci.getSolid(), ci.getColor(),
                    ci.getFillColor(), cp, Double.parseDouble(ci.getXRadius()),
                    Double.parseDouble(ci.getYRadius()), Double.parseDouble(ci.getDegree()));
            LaTeXOutputData code = convert(c);
            addToCurrentUser(c);
            presenter.prepareSuccessView(code);
        }
        catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }

    public void execute(LineInputData li) {
        try {
            ArrayList<CoordinatePair> eps = new ArrayList<>();
            for (String point : li.getEndPoints()) {
                CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                        Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
                eps.add(cp);
            }
            ArrayList<CoordinatePair> mps = new ArrayList<>();
            for (String point : li.getMidPoints()) {
                CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                        Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
                mps.add(cp);
            }
            LineEntity l = new LineEntity(li.getName(), li.getSolid(), li.getColor(), eps, mps);
            LaTeXOutputData code = convert(l);
            addToCurrentUser(l);
            presenter.prepareSuccessView(code);
        }
        catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }


    private void addToCurrentUser(TargetEntity entity) {
        if (userDB == null) {
            return;
        }
        String username = userDB.getCurrentUsername();
        User user = username == null ? null : userDB.get(username);
        if (user != null) {
            user.setEntities(entity);
            //redraw the whole diagram (left list, code box, preview); only called after convert worked
            if (makeDiagram != null) {
                makeDiagram.execute(new ArrayList<>(user.getEntities()));
            }
        }
    }

    //helper for styleCode, translate rgb data into code string
    static String tikzColor(RGBColor c) {
        return "{rgb,255:red," + c.getRed() + ";green," + c.getGreen() + ";blue," + c.getBlue() + "}";
    }

    //helper of all execute, translate Style data into code string
    static String styleCode(String solid, RGBColor lineColor, RGBColor fillColor) {
        String result = "color=" + tikzColor(lineColor);
        if (fillColor != null) {
            result = result + ", fill=" + tikzColor(fillColor);
        }
        result = result + ", " + solid;
        return result;
    }

    //Second part of forming LaTeX from FE, translate general part of FE
    static String functionOptions(FunctionEntity f) {
        double xMin = f.getXMin();
        double xMax = f.getXMax();
        int samples = Math.max(10, Math.min(1000, (int) Math.ceil(10 * (xMax - xMin))));
        return ", domain=" + xMin + ":" + xMax + ", samples=" + samples + ", smooth, variable=\\x";
    }

    //third part of forming LaTeX from FE, translate function part of FE
    static String functionTranslate(FunctionEntity f) {
        return "plot ({\\x}, {" + translate(FunctionEntity.modify(f.getFunction())) + "})";
    }

    static StringBuilder translate(ArrayList<String> tokenFunction) {
        StringBuilder result = new StringBuilder();
        Set<String> trig = Set.of("sin", "cos", "tan", "csc", "sec", "cot");
        Set<String> revTrig = Set.of("arcsin", "arccos", "arctan", "arccsc", "arcsec", "arccot");
        int i = 0;
        boolean previousWasValue = false;
        while (i < tokenFunction.size()) {
            boolean isSign = FunctionEntity.SIGN.contains(tokenFunction.get(i));
            if (!isSign && previousWasValue) {
                result.append("*");          // a value right after a value → multiply
            }
            previousWasValue = !isSign;
            if (FunctionEntity.SIGN.contains(tokenFunction.get(i))) {
                result.append(tokenFunction.get(i));
                i++;
            }
            else if (FunctionEntity.CONSTANT.contains(tokenFunction.get(i))) {
                if (tokenFunction.get(i).equals("x")) {
                    result.append("(\\x)");
                    i++;
                }
                else {
                    result.append(tokenFunction.get(i));
                    i++;
                }
            }
            else if (FunctionEntity.FUNCTIONS.contains(tokenFunction.get(i))) {
                //log function took three token: <log_>, <base number> and <bracket>
                if (tokenFunction.get(i).equals("log_")) {
                    result.append("(ln").append(translate(FunctionEntity.modify(tokenFunction.get(i + 2)))).
                            append("/ln(").append(tokenFunction.get(i + 1)).append("))");
                    i = i + 3;
                }
                else if (trig.contains(tokenFunction.get(i))) {
                    // TikZ has no csc, it calls it cosec
                    String name = tokenFunction.get(i).equals("csc") ? "cosec" : tokenFunction.get(i);
                    // TikZ trig reads its input in degrees; the user's x is radians, so deg() converts it
                    result.append(name).append("(deg").
                            append(translate(FunctionEntity.modify(tokenFunction.get(i + 1)))).append(")");
                    i = i + 2;
                }
                else if (revTrig.contains(tokenFunction.get(i))) {
                    String name = tokenFunction.get(i);
                    String inside = translate(FunctionEntity.modify(tokenFunction.get(i + 1))).toString();
                    // TikZ has no acsc/asec/acot, so use arccsc(u) = arcsin(1/u) and so on
                    if (name.equals("arccsc")) {
                        result.append("rad(asin(1/").append(inside).append("))");
                    }
                    else if (name.equals("arcsec")) {
                        result.append("rad(acos(1/").append(inside).append("))");
                    }
                    else if (name.equals("arccot")) {
                        result.append("rad(atan(1/").append(inside).append("))");
                    }
                    else {
                        // arcsin -> asin etc.; rad() turns TikZ's degree answer back into radians
                        String newFunction = name.substring(0, 1) + name.substring(3, 6);
                        result.append("rad(").append(newFunction).append(inside).append(")");
                    }
                    i = i + 2;
                }
                else {
                    result.append(tokenFunction.get(i))
                            .append(translate(FunctionEntity.modify(tokenFunction.get(i + 1))));
                    i = i + 2;
                }
            }
            else if (FunctionEntity.DIGIT.contains(String.valueOf(tokenFunction.get(i).charAt(0)))) {
                result.append(tokenFunction.get(i));
                i++;
            }
            // the recursion: when hit a bracket
            else {
                result.append("(");
                result.append(translate(FunctionEntity.modify(tokenFunction.get(i).
                        substring(1, tokenFunction.get(i).length() - 1))));
                result.append(")");
                i++;
            }
        }
        return result;
    }

    static String straightShapeTranslate(StraightShapeEntity s) {
        String result = "";
        int i = 0;
        while (i < s.getEdges().size()) {
            CoordinatePair cp = s.getEdges().get(i);
            result = result + "(" + cp.getXAxis() + "," + cp.getYAxis() + ")" + " -- ";
            i++;
        }
        result = result + "  cycle;";
        return result;
    }

    static String curveShapeTranslate(CurveShapeEntity c) {
        String result = "";
        CoordinatePair cp = c.getOrigin();
        result = result + "(" + cp.getXAxis() + "," + cp.getYAxis() + ")" + " ellipse [x radius=" +
                c.getXRadius() + ", y radius=" + c.getYRadius() + ", rotate=" + c.getDegree() + "];";
        return result;
    }

    static String lineTranslate(LineEntity l) {
        String result = "";
        ArrayList<CoordinatePair> eps = l.getEndPoints();
        ArrayList<CoordinatePair> mps = l.getMidPoints();
        if (mps.size() == 2) {
            result = result + "(" + eps.get(0).getXAxis() + "," + eps.get(0).getYAxis() + ") .. controls " +
                    "(" + mps.get(0).getXAxis() + "," + mps.get(0).getYAxis() + ") and " +
                    "(" + mps.get(1).getXAxis() + "," + mps.get(1).getYAxis() + ") .. " +
                    "(" + eps.get(1).getXAxis() + "," + eps.get(1).getYAxis() + ");";
        }
        else if (mps.size() == 1) {
            result = result + "(" + eps.get(0).getXAxis() + "," + eps.get(0).getYAxis() + ") .. controls " +
                    "(" + mps.get(0).getXAxis() + "," + mps.get(0).getYAxis() + ") .. " +
                    "(" + eps.get(1).getXAxis() + "," + eps.get(1).getYAxis() + ");";
        }
        else {
            result = result + "(" + eps.get(0).getXAxis() + "," + eps.get(0).getYAxis() + ") -- " +
                    "(" + eps.get(1).getXAxis() + "," + eps.get(1).getYAxis() + ");";
        }
        return result;
    }
    public LaTeXInteractor(LaTeXOutputBoundary presenter) {
        this(presenter, null);
    }
    public LaTeXInteractor(
            LaTeXOutputBoundary presenter,
            MakeDiagramUserDataAccessInterface userDB) {
        this(presenter, userDB, null);
    }
    public LaTeXInteractor(
            LaTeXOutputBoundary presenter,
            MakeDiagramUserDataAccessInterface userDB,
            MakeDiagramInputBoundary makeDiagram) {
        this.presenter = presenter;
        this.userDB = userDB;
        this.makeDiagram = makeDiagram;
    }
}
