package use_case.LaTeXTranslation;

import entity.*;
import static use_case.LaTeXTranslation.LaTeXInteractor.*;

/**
 * The helper functions that convert LaTeXInputData into
 * LaTeXOutputData in the LaTeXInteractor
 */
public class LaTeXTranslationHelpers {
    public static LaTeXOutputData convert(TargetEntity t) {
        if (t instanceof FunctionEntity) {
            return convert((FunctionEntity) t);
        }
        else if (t instanceof StraightShapeEntity) {
            return convert((StraightShapeEntity) t);
        }
        else if (t instanceof CurveShapeEntity) {
            return convert((CurveShapeEntity) t);
        }
        else if (t instanceof LineEntity) {
            return convert((LineEntity) t);
        }
        else {
            throw new IllegalArgumentException("unknown entity type");
        }
    }

    public static LaTeXOutputData convert(FunctionEntity f) {
        return new LaTeXOutputData("\\draw[" +
                styleCode(f.getStyle().getSolid(), f.getStyle().getLineColor(), null) +
                functionOptions(f) + "]" + functionTranslate(f) + ";");
    }

    public static LaTeXOutputData convert(StraightShapeEntity s) {
        return new LaTeXOutputData("\\draw[" +
                styleCode(s.getStyle().getSolid(), s.getStyle().getLineColor(), s.getStyle().getFillColor()) +
                "]" + " " + straightShapeTranslate(s));
    }

    public static LaTeXOutputData convert(CurveShapeEntity c) {
        return new LaTeXOutputData("\\draw[" +
                styleCode(c.getStyle().getSolid(), c.getStyle().getLineColor(), c.getStyle().getFillColor()) +
                "]" + " " + curveShapeTranslate(c));
    }

    public static LaTeXOutputData convert(LineEntity l) {
        return new LaTeXOutputData("\\draw[" +
                styleCode(l.getStyle().getSolid(), l.getStyle().getLineColor(), l.getStyle().getFillColor()) +
                "]" + " " + lineTranslate(l));
    }
}
