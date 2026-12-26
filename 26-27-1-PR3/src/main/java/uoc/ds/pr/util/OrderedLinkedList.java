package uoc.ds.pr.util;

import edu.uoc.ds.adt.helpers.Position;
import edu.uoc.ds.adt.sequential.Container;
import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.Stack;
import edu.uoc.ds.traversal.Traversal;

public class OrderedLinkedList<E> extends LinkedList<E> {

    public OrderedLinkedList() {
        super();
    }

    @Override
    public Position<E> insertEnd(E e) {
        Traversal<E> positions = this.positions();
        Position<E> current = null;

        if (positions != null && positions.hasNext()) {
            current = positions.next();
        }

        while (current != null &&
                ((Comparable<E>) current.getElem()).compareTo(e) <= 0) {

            current = positions.hasNext() ? positions.next() : null;
        }

        if (current == null) {
            return super.insertEnd(e);
        } else {
            return this.insertBefore(current, e);
        }
    }




}
