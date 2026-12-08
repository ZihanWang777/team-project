package use_case.edit_element;

import entity.*;
import use_case.LaTeXTranslation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import use_case.make_diagram.MakeDiagramInputBoundary;

public class EditElementInteractor implements EditElementInputBoundary{
    private final EditElementDataAccessInterface dataAccess;
    private final EditElementOutputBoundary presenter;
    private final MakeDiagramInputBoundary makeDiagram;

    public EditElementInteractor(EditElementDataAccessInterface dataAccess, EditElementOutputBoundary presenter,
                                 MakeDiagramInputBoundary makeDiagram){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.makeDiagram = makeDiagram;
    }

    @Override
    public void executeEdit(EditElementInputData inputData) {
        if (!isValid(inputData.getIndex())){
            presenter.prepareFailView("Not a valid choice!");
            return;
        }
        TargetEntity oldShape = dataAccess.getElement(inputData.getIndex());
        TargetEntity newShape;
        try {
            newShape = buildEntity(inputData.getNewShapes());
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }
        if (hasSameValue(oldShape, newShape)) {
            presenter.prepareFailView("Please change at least one field before saving.");
            return;
        }

        dataAccess.replace(inputData.getIndex(), newShape);
        makeDiagram.execute(dataAccess.getAllElements());
        EditElementOutputData outputData = new EditElementOutputData(inputData.getIndex(), dataAccess.getAllElements(),
                false);
        presenter.prepareSuccessView(outputData);

    }

    private TargetEntity buildEntity (LaTeXInputData data) {
        if (data instanceof StraightShapeInputData) {
            StraightShapeInputData si = (StraightShapeInputData) data;
            ArrayList<CoordinatePair> cps = new ArrayList<>();
            for (String point : si.getPoints()) {
                CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                        Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
                cps.add(cp);
            }
            StraightShapeEntity s = new StraightShapeEntity(si.getName(), si.getSolid(), si.getColor(),
                    si.getFillColor(), cps);
            return s;
        }
        else if (data instanceof FunctionInputData) {
            FunctionInputData fi = (FunctionInputData) data;
            FunctionEntity f = new FunctionEntity(fi.getName(), fi.getSolid(), fi.getColor(), fi.getFunction(),
                    fi.getXMin(), fi.getXMax());
            return f;
        }
        else if (data instanceof CurveShapeInputData) {
            CurveShapeInputData ci = (CurveShapeInputData) data;
            String point = ci.getOrigin();
            CoordinatePair cp = new CoordinatePair(Double.parseDouble(point.substring(1,point.indexOf(","))),
                    Double.parseDouble(point.substring(point.indexOf(",") + 1 , point.indexOf(")"))));
            CurveShapeEntity c = new CurveShapeEntity(ci.getName(), ci.getSolid(), ci.getColor(),
                    ci.getFillColor(), cp, Double.parseDouble(ci.getXRadius()),
                    Double.parseDouble(ci.getYRadius()), Double.parseDouble(ci.getDegree()));
            return c;
        }
        else if (data instanceof LineInputData) {
            LineInputData li = (LineInputData) data;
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
            return l;
        }
        throw new IllegalArgumentException("unknown entity type");

    }

    @Override
    public void executeDelete(int index) {
        if (!isValid(index)){
            presenter.prepareFailView("Not a valid choice!");
            return;
        }
        dataAccess.delete(index);
        makeDiagram.execute(dataAccess.getAllElements());
        EditElementOutputData outputData = new EditElementOutputData(index, dataAccess.getAllElements(), true);
        presenter.prepareSuccessView(outputData);
    }

    private boolean isValid(int index) {
        int shapesSize = dataAccess.getAllElements().size();
        return index <= shapesSize - 1 && index >= 0;
    }

    //Checks whether two shapes are exactly equal
    private boolean hasSameGeometry(TargetEntity oldShape, TargetEntity newShape) {
        if (oldShape == newShape) return true;

        if (oldShape == null || newShape == null || !oldShape.getClass().equals(newShape.getClass())) return false;

        if (oldShape instanceof StraightShapeEntity && newShape instanceof StraightShapeEntity) {
            StraightShapeEntity sOldShape = (StraightShapeEntity) oldShape;
            StraightShapeEntity sNewShape = (StraightShapeEntity) newShape;
            return sameCoordinateList(sOldShape.getEdges(), sNewShape.getEdges());
        }

        if (oldShape instanceof FunctionEntity && newShape instanceof FunctionEntity) {
            FunctionEntity fOldShape = (FunctionEntity) oldShape;
            FunctionEntity fNewShape = (FunctionEntity) newShape;
            return Objects.equals(fOldShape.getFunction(), fNewShape.getFunction()) &&
                    Double.compare(fOldShape.getXMin(), fNewShape.getXMin()) == 0 &&
                    Double.compare(fOldShape.getXMax(), fNewShape.getXMax()) == 0;
        }

        if (oldShape instanceof CurveShapeEntity && newShape instanceof CurveShapeEntity) {
            CurveShapeEntity cOldShape = (CurveShapeEntity) oldShape;
            CurveShapeEntity cNewShape = (CurveShapeEntity) newShape;
            return sameCoordinate(cOldShape.getOrigin(), cNewShape.getOrigin()) &&
                    Double.compare(cOldShape.getXRadius(), cNewShape.getXRadius()) == 0 &&
                    Double.compare(cOldShape.getYRadius(), cNewShape.getYRadius()) == 0 &&
                    Double.compare(cOldShape.getDegree(), cNewShape.getDegree()) == 0;
        }

        if (oldShape instanceof LineEntity && newShape instanceof LineEntity) {
            LineEntity lOldShape = (LineEntity) oldShape;
            LineEntity lNewShape = (LineEntity) newShape;
            return sameCoordinateList(lOldShape.getEndPoints(), lNewShape.getEndPoints()) &&
                    sameCoordinateList(lOldShape.getMidPoints(), lNewShape.getMidPoints());

        }

        return false;
    }

    private boolean hasSameValue(TargetEntity oldShape, TargetEntity newShape) {
        return hasSameGeometry(oldShape, newShape) &&
                sameStyle(oldShape.getStyle(), newShape.getStyle());

    }
    private boolean sameCoordinateList(List<CoordinatePair> oldList, List<CoordinatePair> newList) {
        if (oldList == newList) return true;

        if (oldList == null || newList == null || oldList.size() != newList.size()) return false;

        for (int i = 0; i < oldList.size(); i++){
            if (!sameCoordinate(oldList.get(i), newList.get(i))) return false;
        }

        return true;
    }

    private boolean sameCoordinate(CoordinatePair p1, CoordinatePair p2) {
        if (p1 == p2) return true;

        if (p1 == null || p2 == null) return false;

        return Math.abs(p1.getXAxis() - p2.getXAxis()) < 0.000000001
                && Math.abs(p1.getYAxis() - p2.getYAxis()) < 0.000000001;
    }

    private boolean sameStyle(Style oldShape, Style newShape) {
        if (oldShape == newShape) return true;

        if (oldShape == null || newShape == null) return false;

        return Objects.equals(oldShape.getSolid(), newShape.getSolid()) &&
                Objects.equals(oldShape.getName(), newShape.getName()) &&
                sameColor(oldShape.getLineColor(), newShape.getLineColor()) &&
                sameColor(oldShape.getFillColor(), newShape.getFillColor());
    }

    private boolean sameColor(RGBColor c1, RGBColor c2) {
        if (c1 == c2) return true;
        if (c1 == null || c2 == null) return false;
        return c1.getRed() == c2.getRed() &&
                c1.getBlue() == c2.getBlue() &&
                c1.getGreen() == c2.getGreen();
    }
}

