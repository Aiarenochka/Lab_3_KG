package main.spaceship;

import main.controller.Point3D;
import java.util.ArrayList;
import java.util.List;

public class SpaceShipModel {

    public List<Point3D[]> getSpaceShipFaces() {
        List<Point3D[]> faces = new ArrayList<>();
        List<Point3D> v = new ArrayList<>();

        // --- 1. ГЕНЕРАЦІЯ ВЕРШИН (За вашими координатами) ---

        // v0: Кінчик носа (Y=7.0)
        v.add(new Point3D(0.0, 7.0, 0.0));

        // Генеруємо кільця (по 12 точок)
        generateRing(v, 5.0, 0.5);  // Кільце 1
        generateRing(v, 4.8, 0.7);  // Кільце 2
        generateRing(v, 1.0, 0.7);  // Кільце 3
        generateRing(v, 0.0, 0.5);  // Кільце 4
        generateRing(v, -2.0, 0.8); // Кільце 5

        // Вершини плавників (Fins) - додані вручну
        // Плавник 1 (+X)
        v.add(new Point3D(2.0, -1.5, 0.05));  // 61
        v.add(new Point3D(2.0, -1.5, -0.05)); // 62
        v.add(new Point3D(2.0, -2.5, 0.05));  // 63
        v.add(new Point3D(2.0, -2.5, -0.05)); // 64
        // Плавник 2 (+Z)
        v.add(new Point3D(0.05, -1.5, 2.0));  // 65
        v.add(new Point3D(-0.05, -1.5, 2.0)); // 66
        v.add(new Point3D(0.05, -2.5, 2.0));  // 67
        v.add(new Point3D(-0.05, -2.5, 2.0)); // 68
        // Плавник 3 (-X)
        v.add(new Point3D(-2.0, -1.5, -0.05));// 69
        v.add(new Point3D(-2.0, -1.5, 0.05)); // 70
        v.add(new Point3D(-2.0, -2.5, -0.05));// 71
        v.add(new Point3D(-2.0, -2.5, 0.05)); // 72
        // Плавник 4 (-Z)
        v.add(new Point3D(-0.05, -1.5, -2.0));// 73
        v.add(new Point3D(0.05, -1.5, -2.0)); // 74
        v.add(new Point3D(-0.05, -2.5, -2.0));// 75
        v.add(new Point3D(0.05, -2.5, -2.0)); // 76

        // --- 2. ГЕНЕРАЦІЯ ГРАНЕЙ ---

        // 1. Ніс (Конус - Triangles)
        for (int i = 0; i < 12; i++) {
            int next = (i + 1) % 12;
            // v0 - tip, v1..12 - ring 1
            faces.add(new Point3D[]{ v.get(0), v.get(next + 1), v.get(i + 1) });
        }

        // 2. З'єднання кілець (Quads)
        addRingStrip(faces, v, 1, 13, 12);  // Перехід носа
        addRingStrip(faces, v, 13, 25, 12); // Основний корпус
        addRingStrip(faces, v, 25, 37, 12); // Хвіст
        addRingStrip(faces, v, 37, 49, 12); // Сопло

        // 3. Дно (Віяло - Triangles)
        // Створюємо центр дна для закриття
        Point3D bottomCenter = new Point3D(0, -2.0, 0);
        for (int i = 0; i < 12; i++) {
            int current = 49 + i;
            int next = 49 + ((i + 1) % 12);
            faces.add(new Point3D[]{ bottomCenter, v.get(current), v.get(next) });
        }

        // 4. Плавники (Boxes)
        // Прив'язуємо до кілець 3 (початок 25) і 4 (початок 37)
        // Індекси плавників зміщені на -1 відносно OBJ, бо List з 0
        addFin(faces, v, 37, 25, 61, 62, 63, 64); // +X
        addFin(faces, v, 40, 28, 65, 66, 67, 68); // +Z
        addFin(faces, v, 43, 31, 69, 70, 71, 72); // -X
        addFin(faces, v, 46, 34, 73, 74, 75, 76); // -Z

        return faces;
    }

    private void generateRing(List<Point3D> v, double y, double r) {
        for (int i = 0; i < 12; i++) {
            // Генеруємо точки по колу
            double angle = Math.toRadians(i * 30);
            double x = r * Math.cos(angle);
            double z = r * Math.sin(angle);
            v.add(new Point3D(x, y, z));
        }
    }

    private void addRingStrip(List<Point3D[]> faces, List<Point3D> v, int start1, int start2, int count) {
        for (int i = 0; i < count; i++) {
            int curr1 = start1 + i;
            int next1 = start1 + ((i + 1) % count);
            int curr2 = start2 + i;
            int next2 = start2 + ((i + 1) % count);
            // Counter-clockwise порядок
            faces.add(new Point3D[]{ v.get(curr1), v.get(curr2), v.get(next2), v.get(next1) });
        }
    }

    private void addFin(List<Point3D[]> faces, List<Point3D> v, int bodyBot, int bodyTop, int fTop1, int fTop2, int fBot1, int fBot2) {
        // Боки
        faces.add(new Point3D[]{ v.get(bodyBot), v.get(bodyTop), v.get(fTop1), v.get(fBot1) });
        faces.add(new Point3D[]{ v.get(bodyTop), v.get(bodyBot), v.get(fBot2), v.get(fTop2) });
        // Торець
        faces.add(new Point3D[]{ v.get(fBot1), v.get(fTop1), v.get(fTop2), v.get(fBot2) });
        // Верх і Низ (закриття)
        faces.add(new Point3D[]{ v.get(bodyTop), v.get(fTop2), v.get(fTop1) });
        faces.add(new Point3D[]{ v.get(bodyBot), v.get(fBot1), v.get(fBot2) });
    }
}