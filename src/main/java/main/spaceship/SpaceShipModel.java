package main.spaceship;

import main.controller.Point3D;
import java.util.ArrayList;
import java.util.List;

public class SpaceShipModel {

    private final List<Point3D> v = new ArrayList<>();

    public SpaceShipModel() {
        initVertices();
    }

    public List<Point3D[]> getSpaceShipFaces() {
        List<Point3D[]> faces = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            int next = (i + 1) % 12;
            faces.add(new Point3D[]{
                    v.get(0),
                    v.get(i + 1),
                    v.get(next + 1)
            });
        }

        addRingStrip(faces, 1, 13, 12);
        addRingStrip(faces, 13, 25, 12);
        addRingStrip(faces, 25, 37, 12);
        addRingStrip(faces, 37, 49, 12);

        for (int i = 0; i < 10; i++) {
            faces.add(new Point3D[]{
                    v.get(49),
                    v.get(49 + i + 2),
                    v.get(49 + i + 1)
            });
        }

        addDoubleSidedFinFaces(faces, 37, 25, 61, 62, 63, 64); // +X
        addDoubleSidedFinFaces(faces, 46, 34, 65, 66, 67, 68); // +Z
        addDoubleSidedFinFaces(faces, 43, 31, 69, 70, 71, 72); // -X
        addDoubleSidedFinFaces(faces, 40, 28, 73, 74, 75, 76); // -Z

        return faces;
    }

    private void initVertices() {
        v.add(new Point3D(0.0000, 7.0000, 0.0000)); // v0

        generateRing(5.0, 0.5);
        generateRing(4.8, 0.7);
        generateRing(1.0, 0.7);
        generateRing(0.0, 0.5);
        generateRing(-2.0, 0.8);

        v.add(new Point3D(2.0, -1.5, 0.05)); v.add(new Point3D(2.0, -1.5, -0.05));
        v.add(new Point3D(2.0, -2.5, 0.05)); v.add(new Point3D(2.0, -2.5, -0.05));

        v.add(new Point3D(0.05, -1.5, 2.0)); v.add(new Point3D(-0.05, -1.5, 2.0));
        v.add(new Point3D(0.05, -2.5, 2.0)); v.add(new Point3D(-0.05, -2.5, 2.0));

        v.add(new Point3D(-2.0, -1.5, 0.05)); v.add(new Point3D(-2.0, -1.5, -0.05));
        v.add(new Point3D(-2.0, -2.5, 0.05)); v.add(new Point3D(-2.0, -2.5, -0.05));

        v.add(new Point3D(0.05, -1.5, -2.0)); v.add(new Point3D(-0.05, -1.5, -2.0));
        v.add(new Point3D(0.05, -2.5, -2.0)); v.add(new Point3D(-0.05, -2.5, -2.0));
    }

    private void generateRing(double y, double r) {
        for (int i = 0; i < 12; i++) {
            double angleRad = Math.toRadians(i * 30);
            v.add(new Point3D(r * Math.cos(angleRad), y, -r * Math.sin(angleRad)));
        }
    }

    private void addRingStrip(List<Point3D[]> faces, int start1, int start2, int count) {
        for (int i = 0; i < count; i++) {
            int curr1 = start1 + i;
            int next1 = start1 + ((i + 1) % count);
            int curr2 = start2 + i;
            int next2 = start2 + ((i + 1) % count);
            faces.add(new Point3D[]{ v.get(curr1), v.get(curr2), v.get(next2), v.get(next1) });
        }
    }

    private void addDoubleSidedFinFaces(List<Point3D[]> faces, int bodyBotIdx, int bodyTopIdx, int v1, int v2, int v3, int v4) {
        addDoubleQuad(faces, bodyBotIdx, bodyTopIdx, v1, v3);
        addDoubleQuad(faces, bodyTopIdx, bodyBotIdx, v4, v2);
        addDoubleQuad(faces, v3, v1, v2, v4);
        addDoubleQuad(faces, bodyTopIdx, v2, v1);
        addDoubleQuad(faces, bodyBotIdx, v3, v4);
    }

    private void addDoubleQuad(List<Point3D[]> faces, int i1, int i2, int i3, int i4) {
        faces.add(new Point3D[]{ v.get(i1), v.get(i2), v.get(i3), v.get(i4) });
        faces.add(new Point3D[]{ v.get(i4), v.get(i3), v.get(i2), v.get(i1) });
    }

    private void addDoubleQuad(List<Point3D[]> faces, int i1, int i2, int i3) {
        faces.add(new Point3D[]{ v.get(i1), v.get(i2), v.get(i3) });
        faces.add(new Point3D[]{ v.get(i3), v.get(i2), v.get(i1) });
    }
}