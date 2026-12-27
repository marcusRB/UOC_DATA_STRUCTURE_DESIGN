package uoc.ds.pr.util;

import edu.uoc.ds.traversal.Iterator;
import edu.uoc.ds.traversal.IteratorArrayImpl;

import java.util.Comparator;

/** Fixed-size vector kept from greatest to smallest. When full, the smallest drops out. */
public class OrderedVector<E> {
    private final E[] data;
    private final Comparator<E> comparator;
    private int num;

    @SuppressWarnings("unchecked")
    public OrderedVector(int length, Comparator<E> comparator) {
        this.data = (E[]) new Object[length];
        this.comparator = comparator;
    }

    /** Inserts the element, or moves it if it is already there and its rank changed. */
    public void update(E elem) {
        delete(elem);
        int pos = 0;
        while (pos < num && comparator.compare(data[pos], elem) >= 0) pos++;
        if (pos == data.length) return;
        int last = (num < data.length) ? num : num - 1;
        for (int i = last; i > pos; i--) data[i] = data[i - 1];
        data[pos] = elem;
        if (num < data.length) num++;
    }

    public void delete(E elem) {
        int pos = 0;
        while (pos < num && !data[pos].equals(elem)) pos++;
        if (pos == num) return;
        for (int i = pos; i < num - 1; i++) data[i] = data[i + 1];
        data[--num] = null;
    }

    public int size() { return num; }

    public boolean isEmpty() { return num == 0; }

    public boolean isFull() { return num == data.length; }

    public Iterator<E> values() { return new IteratorArrayImpl<>(data, num, 0); }
}
