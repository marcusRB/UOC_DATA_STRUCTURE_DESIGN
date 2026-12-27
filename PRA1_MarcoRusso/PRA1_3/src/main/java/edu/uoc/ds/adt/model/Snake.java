package edu.uoc.ds.adt.model;

import edu.uoc.ds.adt.Segment;
import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Iterator;

/**
 * Implementación de ISnake usando el TAD LinkedList.
 * El primer elemento es la cabeza y el último la cola.
 */
public class Snake implements ISnake {

    private final LinkedList<Segment> segments;

    public Snake() {
        this.segments = new LinkedList<>();
    }

    @Override
    public Segment head() {
        return segments.isEmpty() ? null : segments.peekFirst();
    }

    @Override
    public Segment tail() {
        return segments.isEmpty() ? null : segments.peekLast();
    }

    /** Añade un segmento al final (usado al inicializar la serpiente). */
    @Override
    public void addSegment(int x, int y) {
        segments.insertEnd(new Segment(x, y));
    }

    /** Añade un nuevo segmento como nueva cabeza. */
    @Override
    public void addHead(Segment newHead) {
        segments.insertBeginning(newHead);
    }

    /** Elimina y devuelve el último segmento (la cola). */
    @Override
    public Segment deleteTail() {
        if (segments.isEmpty()) return null;
        Segment last = segments.peekLast();
        segments.deleteLast();
        return last;
    }

    @Override
    public int size() {
        return segments.size();
    }

    /** Iterador sobre los segmentos (útil para tests y detección de colisiones). */
    public Iterator<Segment> values() {
        return segments.values();
    }
}