package main.mathUtils;

import javafx.scene.paint.Color;
import main.controller.Point3D;

public class MathUtils {
    private final TransformationMatrix3D transformMatrix;

    public MathUtils(TransformationMatrix3D transformMatrix){
        this.transformMatrix = transformMatrix;
    }

    private Point3D project(double x, double y, double z) {
        return transformMatrix.getProjectedPoint((int)x, (int)y, (int)z);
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

    public Point3D[][][] rotateVertices(Point3D[][][] original, double[] xyz) {
        double radX = Math.toRadians(xyz[0]);
        double radY = Math.toRadians(xyz[1]);
        double radZ = Math.toRadians(xyz[2]);

        double sinX = Math.sin(radX), cosX = Math.cos(radX);
        double sinY = Math.sin(radY), cosY = Math.cos(radY);
        double sinZ = Math.sin(radZ), cosZ = Math.cos(radZ);

        Point3D[][][] rotated = new Point3D[original.length][][];

        for (int i = 0; i < original.length; i++) {
            rotated[i] = new Point3D[original[i].length][];
            for (int j = 0; j < original[i].length; j++) {
                rotated[i][j] = new Point3D[original[i][j].length];
                for (int k = 0; k < original[i][j].length; k++) {
                    Point3D p = original[i][j][k];

                    double x = p.x;
                    double y = p.y;
                    double z = p.z;

                    double y1 = y * cosX - z * sinX;
                    double z1 = y * sinX + z * cosX;
                    double x1 = x;

                    double x2 = x1 * cosY + z1 * sinY;
                    double z2 = -x1 * sinY + z1 * cosY;
                    double y2 = y1;

                    double x3 = x2 * cosZ - y2 * sinZ;
                    double y3 = x2 * sinZ + y2 * cosZ;
                    double z3 = z2;

                    rotated[i][j][k] = new Point3D(x3, y3, z3);
                }
            }
        }
        return rotated;
    }
}