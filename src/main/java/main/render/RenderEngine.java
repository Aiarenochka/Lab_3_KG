package main.render;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;
import main.controller.Point3D;
import main.mathUtils.MathUtils;
import main.mathUtils.TransformationMatrix3D;
import java.util.Arrays;

public class RenderEngine {
    private final GraphicsContext gc;
    private final TransformationMatrix3D transformMatrix;
    private final MathUtils math;

    private double[][] zBuffer;
    private final PixelWriter pixelWriter;
    private int width, height;

    private final int pixelSize;
    private boolean useZBuffer;

    public RenderEngine(Canvas canvas, TransformationMatrix3D transformMatrix, boolean useZBuffer, int pixelSize) {
        this.gc = canvas.getGraphicsContext2D();
        this.transformMatrix = transformMatrix;
        this.pixelWriter = canvas.getGraphicsContext2D().getPixelWriter();
        this.width = (int) canvas.getWidth();
        this.height = (int) canvas.getHeight();
        this.pixelSize = pixelSize;
        this.useZBuffer = useZBuffer;
        this.math = new MathUtils(transformMatrix);

        if (width > 0 && height > 0) {
            zBuffer = new double[width][height];
        } else {
            zBuffer = new double[1][1];
        }
    }

    public void setUseZBuffer(boolean useZBuffer){ this.useZBuffer = useZBuffer; }

    public void updateSize(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) return;
        if (newWidth != width || newHeight != height) {
            this.width = newWidth;
            this.height = newHeight;
            this.zBuffer = new double[width][height];
        }
    }

    public void initializeZBuffer() {
        if (zBuffer == null) return;
        for (double[] row : zBuffer) {
            Arrays.fill(row, Double.NEGATIVE_INFINITY);
        }
    }

    public void clearCanvas(){
        gc.clearRect(0, 0, width, height);
    }

    public void drawLineBresenham(int x1, int y1, int z1_world, int x2, int y2, int z2_world, Color color) {
        Point3D p1 = transformMatrix.getProjectedPoint(x1, y1, z1_world);
        Point3D p2 = transformMatrix.getProjectedPoint(x2, y2, z2_world);

        drawBresenhamInternal((int)p1.x, (int)p1.y, p1.z + 1.0, (int)p2.x, (int)p2.y, p2.z + 1.0, color);
    }

    private void drawBresenhamInternal(int x1, int y1, double z1, int x2, int y2, double z2, Color color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int incX = Integer.compare(x2 - x1, 0);
        int incY = Integer.compare(y2 - y1, 0);
        int d = Math.max(dx, dy);

        int x = x1;
        int y = y1;

        for(int i = 0; i <= d; i++){
            double t = (d == 0) ? 1.0 : ((double)i / d);
            double z = z1 + (z2 - z1) * t;
            drawPixelZ(x, y, z, color);

            int xErr = dx * i;
            int yErr = dy * i;
            if (d > 0) {
                x = x1 + (xErr * incX) / d;
                y = y1 + (yErr * incY) / d;
            }
        }
    }

    public void drawPixelZ(int x, int y, double z, Color color) {
        if (x < 0 || x >= width || y < 0 || y >= height) return;

        if (!useZBuffer || z >= zBuffer[x][y] - 0.0001) {
            zBuffer[x][y] = z;
            pixelWriter.setColor(x, y, color);

            if (pixelSize > 1) {
                for (int dx = 0; dx < pixelSize; dx++) {
                    for (int dy = 0; dy < pixelSize; dy++) {
                        if (x + dx < width && y + dy < height)
                            pixelWriter.setColor(x + dx, y + dy, color);
                    }
                }
            }
        }
    }

    public void drawFace(Point3D p1, Point3D p2, Point3D p3, Point3D p4, Color baseColor){
        double v1x = p2.x - p1.x;
        double v1y = p2.y - p1.y;
        double v2x = p3.x - p1.x;
        double v2y = p3.y - p1.y;

        if ((v1x * v2y - v1y * v2x) > 0) return;

        Color color = math.calculateShading(p1, p2, p3, baseColor);

        fillTriangleZ(p1, p2, p3, color);
        if(p4 != null) fillTriangleZ(p1, p3, p4, color);
    }

    public void fillTriangleZ(Point3D p1, Point3D p2, Point3D p3, Color color) {
        int minX = (int) Math.max(0, Math.floor(Math.min(p1.x, Math.min(p2.x, p3.x))));
        int maxX = (int) Math.min(width - 1, Math.ceil(Math.max(p1.x, Math.max(p2.x, p3.x))));
        int minY = (int) Math.max(0, Math.floor(Math.min(p1.y, Math.min(p2.y, p3.y))));
        int maxY = (int) Math.min(height - 1, Math.ceil(Math.max(p1.y, Math.max(p2.y, p3.y))));

        double denominator = (p2.y - p3.y) * (p1.x - p3.x) + (p3.x - p2.x) * (p1.y - p3.y);
        if (Math.abs(denominator) < 1e-9) return;

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double w1 = ((p2.y - p3.y) * (x - p3.x) + (p3.x - p2.x) * (y - p3.y)) / denominator;
                double w2 = ((p3.y - p1.y) * (x - p3.x) + (p1.x - p3.x) * (y - p3.y)) / denominator;
                double w3 = 1.0 - w1 - w2;

                if (w1 >= 0 && w2 >= 0 && w3 >= 0) {
                    double z = w1 * p1.z + w2 * p2.z + w3 * p3.z;
                    drawPixelZ(x, y, z, color);
                }
            }
        }
    }
}