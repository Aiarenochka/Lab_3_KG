package main.controller;

public class Edge {
    public Point3D start, end;
    public Edge(Point3D start, Point3D end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public String toString() {
        return start + " -> " + end;
    }
}