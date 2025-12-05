package main.mathUtils;

import javafx.scene.paint.Color;
import main.controller.Point3D;

public class MathUtils {
    private final TransformationMatrix3D transformMatrix;

    public MathUtils(TransformationMatrix3D transformMatrix){
        this.transformMatrix = transformMatrix;
    }

    private Point3D project(double x, double y, double z) {
        // ВИПРАВЛЕНО: Прибрано зайве приведення до (int).
        // Передаємо точні double координати в матрицю.
        return transformMatrix.getProjectedPoint(x, y, z);
    }

    public Point3D getProject(double x, double y, double z){
        return project(x, y, z);
    }

    public int cellNum(int start, int num, int cellSize){
        return start + cellSize * num;
    }

    public Color calculateShading(Point3D p1, Point3D p2, Point3D p3, Color baseColor) {
        double ax = p2.x - p1.x;
        double ay = p2.y - p1.y;

        double bx = p3.x - p1.x;
        double by = p3.y - p1.y;

        double normalZ = ax * by - ay * bx;

        double intensity = Math.abs(normalZ / 50000.0);
        if(intensity > 1) intensity = 1;

        return baseColor.deriveColor(0, 1, 0.4 + (intensity * 0.6), 1);
    }
}