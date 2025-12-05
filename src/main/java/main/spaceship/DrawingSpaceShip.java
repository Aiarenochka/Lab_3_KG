package main.spaceship;

import javafx.scene.paint.Color;
import main.controller.Point3D;
import main.mathUtils.MathUtils;
import main.render.RenderEngine;
import java.util.List;

public class DrawingSpaceShip {
    private final MathUtils math;
    private Color userColor;
    private int cellSize;

    private boolean showFigureFace, showFigureFrame;
    private final SpaceShipModel shipModel = new SpaceShipModel();
    private final RenderEngine render;

    public DrawingSpaceShip(MathUtils math, RenderEngine render, Color userColor,
                            int cellSize, boolean showFigureFace, boolean showFigureFrame){
        this.math = math;
        this.render = render;
        this.userColor = userColor;
        this.cellSize = cellSize;
        this.showFigureFace = showFigureFace;
        this.showFigureFrame = showFigureFrame;
    }

    public void setCellSize(int cellSize){ this.cellSize = cellSize; }
    public void setShowFigureFace(boolean showFigureFace){ this.showFigureFace = showFigureFace; }
    public void setShowFigureFrame(boolean showFigureFrame){ this.showFigureFrame = showFigureFrame; }
    public void setColorPicker(Color color){ this.userColor = color; }

    public void drawShape(int centerX, int centerY, int centerZ) {
        List<Point3D[]> faces = shipModel.getSpaceShipFaces();
        double scale = cellSize / 3.0;

        int i = 0;
        for (Point3D[] face : faces) {
            Point3D[] transformedFace = new Point3D[face.length];

            for (int j = 0; j < face.length; j++) {
                double xLocal = face[j].x * scale;
                // Зсуваємо вниз (-2.0), щоб центр обертання був посередині ракети
                double yLocal = (face[j].y - 2.0) * scale;
                double zLocal = face[j].z * scale;
                // Інвертуємо Y, бо в JavaFX (0,0) зліва зверху
                transformedFace[j] = new Point3D(centerX + (int)xLocal, centerY - (int)yLocal, centerZ + (int)zLocal);
            }

            // Проєктуємо
            Point3D p1 = math.getProject(transformedFace[0].x, transformedFace[0].y, transformedFace[0].z);
            Point3D p2 = math.getProject(transformedFace[1].x, transformedFace[1].y, transformedFace[1].z);
            Point3D p3 = math.getProject(transformedFace[2].x, transformedFace[2].y, transformedFace[2].z);
            Point3D p4 = (transformedFace.length > 3) ?
                    math.getProject(transformedFace[3].x, transformedFace[3].y, transformedFace[3].z) : null;

            if(showFigureFace) {
                Color faceColor;
                // Логіка кольорів для НОВОЇ моделі (90 полігонів)
                if (i < 12) {
                    faceColor = Color.TOMATO; // Ніс (12)
                } else if (i < 24) {
                    faceColor = Color.WHITESMOKE; // Верхній перехід (12)
                } else if (i < 36) {
                    faceColor = Color.LIGHTGREY; // Корпус (12)
                } else if (i < 48) {
                    faceColor = Color.DIMGRAY; // Хвіст (12)
                } else if (i < 60) {
                    faceColor = Color.DARKSLATEGRAY; // Сопло (12)
                } else if (i < 70) {
                    faceColor = Color.BLACK; // Дно (10)
                } else {
                    faceColor = Color.FIREBRICK; // Плавники (20)
                }

                render.drawFace(p1, p2, p3, p4, faceColor);
            }

            // Каркас (якщо увімкнено)
            if(showFigureFrame) {
                render.drawLineBresenham((int)transformedFace[0].x, (int)transformedFace[0].y, (int)transformedFace[0].z,
                        (int)transformedFace[1].x, (int)transformedFace[1].y, (int)transformedFace[1].z, userColor);
                render.drawLineBresenham((int)transformedFace[1].x, (int)transformedFace[1].y, (int)transformedFace[1].z,
                        (int)transformedFace[2].x, (int)transformedFace[2].y, (int)transformedFace[2].z, userColor);

                if (p4 != null) {
                    // Для чотирикутників
                    render.drawLineBresenham((int)transformedFace[2].x, (int)transformedFace[2].y, (int)transformedFace[2].z,
                            (int)transformedFace[3].x, (int)transformedFace[3].y, (int)transformedFace[3].z, userColor);
                    render.drawLineBresenham((int)transformedFace[3].x, (int)transformedFace[3].y, (int)transformedFace[3].z,
                            (int)transformedFace[0].x, (int)transformedFace[0].y, (int)transformedFace[0].z, userColor);
                } else {
                    // Для трикутників
                    render.drawLineBresenham((int)transformedFace[2].x, (int)transformedFace[2].y, (int)transformedFace[2].z,
                            (int)transformedFace[0].x, (int)transformedFace[0].y, (int)transformedFace[0].z, userColor);
                }
            }
            i++;
        }
    }
}