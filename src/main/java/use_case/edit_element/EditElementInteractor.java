package use_case.edit_element;

import entity.*;
import use_case.LaTeXTranslation.*;

import java.util.ArrayList;

public class EditElementInteractor implements EditElementInputBoundary{
    private final EditElementDataAccessInterface dataAccess;
    private final EditElementOutputBoundary presenter;

    public EditElementInteractor(EditElementDataAccessInterface dataAccess, EditElementOutputBoundary presenter){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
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
        dataAccess.replace(inputData.getIndex(), newShape);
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
        EditElementOutputData outputData = new EditElementOutputData(index, dataAccess.getAllElements(), true);
        presenter.prepareSuccessView(outputData);
    }

    private boolean isValid(int index) {
        int shapesSize = dataAccess.getAllElements().size();
        return index <= shapesSize - 1 && index >= 0;
    }
}
