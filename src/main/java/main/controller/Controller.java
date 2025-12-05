package main.controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.*;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import main.mathUtils.*;
import main.render.*;
import main.spaceship.*;

public class Controller {
    @FXML private Canvas canvas;
    @FXML private ColorPicker colorPicker;
    @FXML private CheckBox chkShowCenter;
    @FXML private CheckBox chkAutoRotate;
    @FXML private CheckBox chkShowFigureFace;
    @FXML private CheckBox chkFigureFrame;
    @FXML private CheckBox chkRotateX, chkRotateY, chkRotateZ;
    @FXML private CheckBox chkZBuffer;
    @FXML private Slider sliderRotationSpeed;
    @FXML private Slider sliderAutoRotationSpeed;
    @FXML private Slider sliderCellSize;

    private final TransformationMatrix3D transformMatrix = new TransformationMatrix3D();
    private MathUtils math;
    private RenderEngine render;
    private DrawingSpaceShip drawingSpaceShip;

    private int cellSize;
    private int movingStep;
    private int rotationSpeed;

    private int X0, Y0, Z0;
    private double rotationCenterX, rotationCenterY, rotationCenterZ;

    private boolean showCenterPoint = false;
    private boolean[] isRotateAxes;
    private boolean showFigureFace = true;
    private boolean showFigureFrame = false; // Вимкнено каркас для краси
    private boolean useZBuffer = true;

    private boolean autoRotate = true;
    AnimationTimer animationTimer;
    private double rotationAnglePerFrame;

    @FXML
    public void initialize(){
        // Розмір пікселя 1 = максимальна якість
        int pixelSize = 1;
        cellSize = 120;
        int gridSize = 1;
        movingStep = 10;
        rotationSpeed = 5;
        rotationAnglePerFrame = 0.5;

        X0 = 0; Y0 = 0; Z0 = 0;
        rotationCenterX = X0; rotationCenterY = Y0; rotationCenterZ = Z0;
        isRotateAxes = new boolean[]{false, true, false};

        transformMatrix.translate(canvas.getWidth() / 2, canvas.getHeight() / 2, 0);
        transformMatrix.rotateX(-20); // Нахил для кращого огляду

        colorPicker.setValue(Color.BLACK);

        math = new MathUtils(transformMatrix);
        render = new RenderEngine(canvas, transformMatrix, useZBuffer, cellSize, pixelSize, gridSize);
        drawingSpaceShip = new DrawingSpaceShip(math, render, colorPicker.getValue(), cellSize,
                showFigureFace, showFigureFrame);

        chkShowCenter.setSelected(showCenterPoint);
        chkAutoRotate.setSelected(autoRotate);
        chkShowFigureFace.setSelected(showFigureFace);
        chkFigureFrame.setSelected(showFigureFrame);
        chkZBuffer.setSelected(useZBuffer);

        chkRotateX.setSelected(isRotateAxes[0]);
        chkRotateY.setSelected(isRotateAxes[1]);
        chkRotateZ.setSelected(isRotateAxes[2]);

        sliderRotationSpeed.valueProperty().addListener(
                (obs, oldVal, newVal) -> rotationSpeed = newVal.intValue());
        sliderAutoRotationSpeed.valueProperty().addListener(
                (obs, oldVal, newVal) -> rotationAnglePerFrame = newVal.doubleValue()
        );

        sliderCellSize.setValue(cellSize);
        sliderCellSize.valueProperty().addListener((obs, oldVal, newVal) -> {
            cellSize = newVal.intValue();
            render.setCellSize(cellSize);
            drawingSpaceShip.setCellSize(cellSize);
            drawFigure();
        });

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateAutoRotation();
            }
        };
        if (autoRotate) animationTimer.start();

        canvas.sceneProperty().addListener((observable, oldValue, newScene) -> {
            if (newScene != null) {
                setupCanvasEvents();
                canvas.widthProperty().bind(canvas.getScene().widthProperty().subtract(350));
                canvas.heightProperty().bind(canvas.getScene().heightProperty().subtract(50));

                canvas.widthProperty().addListener(e -> {
                    transformMatrix.reset();
                    transformMatrix.translate(canvas.getWidth()/2, canvas.getHeight()/2, 0);
                    drawFigure();
                });
            }
        });

        drawFigure();
    }

    @FXML private void handleDrawButton() { drawFigure(); }
    @FXML private void handleShowCenterPoint(){ showCenterPoint = chkShowCenter.isSelected(); drawFigure(); }
    @FXML private void handleResetTransform() {
        transformMatrix.reset();
        transformMatrix.translate(canvas.getWidth() / 2, canvas.getHeight() / 2, 0);
        transformMatrix.rotateX(-20);
        sliderCellSize.setValue(120);
        drawFigure();
    }
    @FXML private void handleAutoRotateToggle() {
        autoRotate = chkAutoRotate.isSelected();
        if (autoRotate) animationTimer.start(); else animationTimer.stop();
    }
    @FXML private void handleDrawFace(){
        showFigureFace = chkShowFigureFace.isSelected();
        drawingSpaceShip.setShowFigureFace(showFigureFace);
        drawFigure();
    }
    @FXML private void handleDrawFrameOfFigure(){
        showFigureFrame = chkFigureFrame.isSelected();
        drawingSpaceShip.setShowFigureFrame(showFigureFrame);
        drawFigure();
    }
    @FXML private void handleAxisChange(){
        isRotateAxes[0] = chkRotateX.isSelected();
        isRotateAxes[1] = chkRotateY.isSelected();
        isRotateAxes[2] = chkRotateZ.isSelected();
    }
    @FXML private void handleZBufferToggle(){
        useZBuffer = chkZBuffer.isSelected();
        render.setUseZBuffer(useZBuffer);
        drawFigure();
    }

    private void updateAutoRotation() {
        TransformationMatrix3D rotationStep = new TransformationMatrix3D();
        rotationStep.rotateAroundPoint(rotationAnglePerFrame, rotationCenterX, rotationCenterY, rotationCenterZ, isRotateAxes);
        transformMatrix.multiply(rotationStep);
        drawFigure();
    }

    private void setupCanvasEvents(){
        canvas.getScene().setOnKeyPressed(this::handleKeyPress);
        canvas.requestFocus();
    }

    private void handleKeyPress(KeyEvent e){
        KeyCode code = e.getCode();
        TransformationMatrix3D tempTransform = new TransformationMatrix3D();

        switch (code) {
            case W -> tempTransform.translate(0, -movingStep, 0);
            case S -> tempTransform.translate(0, movingStep, 0);
            case A -> tempTransform.translate(-movingStep, 0, 0);
            case D -> tempTransform.translate(movingStep, 0, 0);
            case Q -> sliderCellSize.setValue(sliderCellSize.getValue() - 5);
            case E -> sliderCellSize.setValue(sliderCellSize.getValue() + 5);
            case R -> tempTransform.rotateAroundPoint(rotationSpeed, rotationCenterX, rotationCenterY, rotationCenterZ, isRotateAxes);
            case F -> tempTransform.rotateAroundPoint(-rotationSpeed, rotationCenterX, rotationCenterY, rotationCenterZ, isRotateAxes);
            case X -> { isRotateAxes[0] = !isRotateAxes[0]; updateAxisCheckBoxes(); }
            case Y -> { isRotateAxes[1] = !isRotateAxes[1]; updateAxisCheckBoxes(); }
            case Z -> { isRotateAxes[2] = !isRotateAxes[2]; updateAxisCheckBoxes(); }
        }

        transformMatrix.multiply(tempTransform);
        drawFigure();
    }
    private void updateAxisCheckBoxes() {
        chkRotateX.setSelected(isRotateAxes[0]);
        chkRotateY.setSelected(isRotateAxes[1]);
        chkRotateZ.setSelected(isRotateAxes[2]);
    }

    private void drawFigure(){
        if (canvas.getWidth() <= 0 || canvas.getHeight() <= 0) return;

        render.updateSize((int)canvas.getWidth(), (int)canvas.getHeight());
        render.clearCanvas();
        render.initializeZBuffer();

        if(showCenterPoint) render.drawCenter((int)rotationCenterX, (int)rotationCenterY, (int)rotationCenterZ);

        drawingSpaceShip.setColorPicker(colorPicker.getValue());
        drawingSpaceShip.drawShape(0, 0, 0);
    }
}