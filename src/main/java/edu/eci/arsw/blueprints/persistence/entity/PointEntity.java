package edu.eci.arsw.blueprints.persistence.entity;

import edu.eci.arsw.blueprints.model.Point;
import jakarta.persistence.Embeddable;

@Embeddable
public class PointEntity {

    private int x;
    private int y;

    public PointEntity() {}

    public PointEntity(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Point toModel() {
        return new Point(x, y);
    }

    public static PointEntity fromModel(Point point) {
        return new PointEntity(point.x(), point.y());
    }

    // Getters y Setters
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PointEntity that)) return false;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "PointEntity{x=" + x + ", y=" + y + "}";
    }
}