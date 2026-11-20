package uoc.ds.pr.util;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.Stack;
import edu.uoc.ds.exceptions.EmptyContainerException;

/**
 * Unbounded (dynamic) stack, built exactly as PEC1 Ejercicio 4
 * says: "extension of LinkedList that implements the Stack interface".
 * The top of the stack is the FIRST node of the list, so push/pop/peek are
 * O(1) (deleting the last node of a singly linked list would be O(n)).
 * Validated by the provided test util.StackLinkedListTest.
 */
public class StackLinkedList<E> extends LinkedList<E> implements Stack<E> {

    public StackLinkedList() {
        super();
    }

    /** O(1) */
    @Override
    public void push(E elem) {
        insertBeginning(elem);
    }

    /** O(1). Pre: the stack is not empty (module 3, Stack contract). */
    @Override
    public E pop() {
        if (isEmpty()) throw new EmptyContainerException();
        return deleteFirst();
    }

    /** O(1). Pre: the stack is not empty. */
    @Override
    public E peek() {
        if (isEmpty()) throw new EmptyContainerException();
        return values().next();
    }
}
