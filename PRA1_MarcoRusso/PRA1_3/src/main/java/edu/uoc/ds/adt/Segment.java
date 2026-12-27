package edu.uoc.ds.adt;

/**
 * Representa una celda {x, y} de la serpiente.
 * Dos Segment son iguales si comparten coordenadas.
 */
public class Segment {
    private final int x;
    private final int y;

    public Segment(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Segment)) return false;
        Segment s = (Segment) o;
        return x == s.x && y == s.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        return "{" + x + "," + y + "}";
    }
}