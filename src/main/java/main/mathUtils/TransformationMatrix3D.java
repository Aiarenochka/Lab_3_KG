package main.mathUtils;

import javafx.geometry.Point2D;
import main.controller.Point3D;

public class TransformationMatrix3D {
    private double[][] matrix;
    private static final double PROJECTION_CENTER_C = 10000.0;

    public TransformationMatrix3D() {
        setIdentity();
    }

    public void setIdentity() {
        matrix = new double[][]{
                {1, 0, 0, 0},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        };
    }

    public void reset() {
        setIdentity();
    }

    public void multiply(TransformationMatrix3D other) {
        double[][] res = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                res[i][j] = this.matrix[i][0] * other.matrix[0][j] +
                        this.matrix[i][1] * other.matrix[1][j] +
                        this.matrix[i][2] * other.matrix[2][j] +
                        this.matrix[i][3] * other.matrix[3][j];
            }
        }
        this.matrix = res;
    }

    public Point2D transform(double x, double y, double z){
        double[] vec = new double[] {x, y, z, 1};
        double[] res = new double[4];
        for(int i = 0; i < 4; i++){
            res[i] = 0;
            for(int j = 0; j < 4; j++){
                res[i] += matrix[i][j] * vec[j];
            }
        }
        double w = 1 - (res[2] / PROJECTION_CENTER_C);
        double px = res[0] / w;
        double py = res[1] / w;

        return new Point2D(px, py);
    }

    public void translate(double tx, double ty, double tz){
        TransformationMatrix3D translation = new TransformationMatrix3D();
        translation.matrix = new double[][] {
                {1, 0, 0, tx},
                {0, 1, 0, ty},
                {0, 0, 1, tz},
                {0, 0, 0, 1}
        };
        multiply(translation);
    }

    public void scale(double sx, double sy, double sz){
        TransformationMatrix3D scaling = new TransformationMatrix3D();
        scaling.matrix = new double[][] {
                {sx, 0, 0, 0},
                {0, sy, 0, 0},
                {0, 0, sz, 0},
                {0, 0, 0, 1}
        };
        multiply(scaling);
    }

    public void rotateZ(double angleDegrees){
        double angleRadians = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        TransformationMatrix3D rotation = new TransformationMatrix3D();
        rotation.matrix = new double[][]{
                {cos, -sin, 0, 0},
                {sin, cos, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        };
        multiply(rotation);
    }
    public void rotateX(double angleDegrees){
        double angleRadians = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        TransformationMatrix3D rotation = new TransformationMatrix3D();
        rotation.matrix = new double[][]{
                {1, 0, 0, 0},
                {0, cos, -sin, 0},
                {0, sin, cos, 0},
                {0, 0, 0, 1}
        };
        multiply(rotation);
    }
    public void rotateY(double angleDegrees){
        double angleRadians = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        TransformationMatrix3D rotation = new TransformationMatrix3D();
        rotation.matrix = new double[][]{
                {cos, 0, sin, 0},
                {0, 1, 0, 0},
                {-sin, 0, cos, 0},
                {0, 0, 0, 1}
        };
        multiply(rotation);
    }
    public void rotateAroundPoint(double angle, double cx, double cy, double cz,
                                  boolean[] axes) {
        translate(-cx, -cy, -cz);
        if (axes[0]) rotateX(angle);
        if (axes[1]) rotateY(angle);
        if (axes[2]) rotateZ(angle);
        translate(cx, cy, cz);
    }

    public Point3D getProjectedPoint(double x, double y, double z) {
        double[] res = multiplyVector(x, y, z);
        double w = 1 - (res[2] / PROJECTION_CENTER_C);

        if (Math.abs(w) < 1e-6) w = 1e-6;

        return new Point3D(res[0] / w, res[1] / w, res[2]);
    }

    private double[] multiplyVector(double x, double y, double z) {
        double[] vec = {x, y, z, 1};
        double[] res = new double[4];
        for (int i = 0; i < 4; i++) {
            res[i] = matrix[i][0] * vec[0] +
                    matrix[i][1] * vec[1] +
                    matrix[i][2] * vec[2] +
                    matrix[i][3] * vec[3];
        }
        return res;
    }
}