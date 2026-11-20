package uoc.ds.pr.util;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Traversal;

/**
 * Ordered linked list required by PEC1 Ejercicio 4 ("lista encadenada
 * ordenada: OrderedLinkedList"). It is not in DSLib; as the forum says, it extends
 * LinkedList and adds the ordered insertion.
 *
 * Elements stay in ascending order (ties keep arrival order).
 * Cost: O(1) when the element is not older than the last one (visits normally
 * arrive in chronological order) and O(n) otherwise.
 */
public class OrderedLinkedList<E extends Comparable<E>> extends LinkedList<E> {

    /** Greatest element so far: O(1) access to the end of the order. */
    private E lastElem;

    /** Inserts {@code elem} in the position that keeps the list sorted. */
    public void insertOrdered(E elem) {
        if (lastElem == null || lastElem.compareTo(elem) <= 0) {
            lastElem = elem;
            insertEnd(elem);
        } else {
            insertBeforeFirstGreater(elem);
        }
    }

    /** Only reached when elem is older than lastElem, so a greater node always exists. */
    private void insertBeforeFirstGreater(E elem) {
        Traversal<E> traversal = positions();
        var position = traversal.next();
        while (position.getElem().compareTo(elem) <= 0) {
            position = traversal.next();
        }
        insertBefore(position, elem);
    }
}
