package main.spaceship;

import main.controller.Point3D;
import java.util.ArrayList;
import java.util.List;

public class SpaceShipModel {

    // Список для зберігання всіх вершин моделі
    private final List<Point3D> v = new ArrayList<>();

    public SpaceShipModel() {
        initVertices();
    }

    /**
     * Повертає список граней.
     */
    public List<Point3D[]> getSpaceShipFaces() {
        List<Point3D[]> faces = new ArrayList<>();

        // --- ГЕНЕРАЦІЯ ГРАНЕЙ (Faces) ---

        // 1. Носовий конус (12 трикутників)
        for (int i = 0; i < 12; i++) {
            int next = (i + 1) % 12;
            faces.add(new Point3D[]{
                    v.get(0),           // v1 (top)
                    v.get(next + 1),    // next in ring
                    v.get(i + 1)        // current in ring
            });
        }

        // 2. Перехід від конуса до корпусу (12 чотирикутників)
        addRingStrip(faces, 1, 13, 12);

        // 3. Основний циліндр корпусу (12 чотирикутників)
        addRingStrip(faces, 13, 25, 12);

        // 4. Перехід до хвоста (12 чотирикутників)
        addRingStrip(faces, 25, 37, 12);

        // 5. Сопло двигуна (12 чотирикутників)
        addRingStrip(faces, 37, 49, 12);

        // 6. Закриття дна (10 трикутників - віяло)
        // ВИПРАВЛЕНО: Змінено порядок точок, щоб нормаль дивилася ВНИЗ, а не всередину.
        for (int i = 0; i < 10; i++) {
            faces.add(new Point3D[]{
                    v.get(49),             // центр віяла на краю
                    v.get(49 + i + 2),     // B (Поміняли місцями з A)
                    v.get(49 + i + 1)      // A
            });
        }

        // 7. Стабілізатори (Плавники) - 4 шт
        // (Зберігаємо правильну логіку з минулого разу)
        addFinFaces(faces, 37, 25, 61, 62, 63, 64); // +X
        addFinFaces(faces, 46, 34, 65, 66, 67, 68); // +Z (виправлено кріплення)
        addFinFaces(faces, 43, 31, 69, 70, 71, 72); // -X
        addFinFaces(faces, 40, 28, 73, 74, 75, 76); // -Z (виправлено кріплення)

        return faces;
    }

    // --- Допоміжні методи ---

    private void initVertices() {
        // v1: Кінчик носа
        v.add(new Point3D(0.0000, 7.0000, 0.0000));

        // Генеруємо кільця
        generateRing(5.0, 0.5);  // Кільце 1 (v2-v13)
        generateRing(4.8, 0.7);  // Кільце 2 (v14-v25)
        generateRing(1.0, 0.7);  // Кільце 3 (v26-v37)
        generateRing(0.0, 0.5);  // Кільце 4 (v38-v49)
        generateRing(-2.0, 0.8); // Кільце 5 (v50-v61)

        // Вершини плавників
        // Плавник 1 (+X)
        v.add(new Point3D(2.0, -1.5, 0.05)); v.add(new Point3D(2.0, -1.5, -0.05));
        v.add(new Point3D(2.0, -2.5, 0.05)); v.add(new Point3D(2.0, -2.5, -0.05));
        // Плавник 2 (+Z)
        v.add(new Point3D(0.05, -1.5, 2.0)); v.add(new Point3D(-0.05, -1.5, 2.0));
        v.add(new Point3D(0.05, -2.5, 2.0)); v.add(new Point3D(-0.05, -2.5, 2.0));
        // Плавник 3 (-X)
        v.add(new Point3D(-2.0, -1.5, -0.05)); v.add(new Point3D(-2.0, -1.5, 0.05));
        v.add(new Point3D(-2.0, -2.5, -0.05)); v.add(new Point3D(-2.0, -2.5, 0.05));
        // Плавник 4 (-Z)
        v.add(new Point3D(-0.05, -1.5, -2.0)); v.add(new Point3D(0.05, -1.5, -2.0));
        v.add(new Point3D(-0.05, -2.5, -2.0)); v.add(new Point3D(0.05, -2.5, -2.0));
    }

    private void generateRing(double y, double r) {
        for (int i = 0; i < 12; i++) {
            double angleDeg = i * 30;
            double angleRad = Math.toRadians(angleDeg);
            double x = r * Math.cos(angleRad);
            double z = -r * Math.sin(angleRad);
            v.add(new Point3D(x, y, z));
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

    private void addFinFaces(List<Point3D[]> faces, int bodyBotIdx, int bodyTopIdx, int v1, int v2, int v3, int v4) {
        faces.add(new Point3D[]{ v.get(bodyBotIdx), v.get(bodyTopIdx), v.get(v1), v.get(v3) });
        faces.add(new Point3D[]{ v.get(bodyTopIdx), v.get(bodyBotIdx), v.get(v4), v.get(v2) });
        faces.add(new Point3D[]{ v.get(v3), v.get(v1), v.get(v2), v.get(v4) });
        faces.add(new Point3D[]{ v.get(bodyTopIdx), v.get(v2), v.get(v1) });
        faces.add(new Point3D[]{ v.get(bodyBotIdx), v.get(v3), v.get(v4) });
    }
}