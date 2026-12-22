package uoc.ds.pr.util;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderedLinkedListTest {
    LinkedList<Integer> orderedLinkedList;

    @BeforeEach
    public void setUp() {
        orderedLinkedList = new OrderedLinkedList<>();
        orderedLinkedList.insertEnd(6);
        orderedLinkedList.insertEnd(5);
        orderedLinkedList.insertEnd(3);
        orderedLinkedList.insertEnd(1);
        orderedLinkedList.insertEnd(2);
    }

    @Test
    public void insertEndTest() {
        assertEquals(5, orderedLinkedList.size());
        orderedLinkedList.insertEnd(6);
        assertEquals(6, orderedLinkedList.size());
    }

    @Test
    public void iteratorTest() {
        assertEquals(5, orderedLinkedList.size());

        Iterator<Integer> it = orderedLinkedList.values();

        assertTrue(it.hasNext());

        int value = it.next();
        assertEquals(1, value);

        value = it.next();
        assertTrue(it.hasNext());
        assertEquals(2, value);

        value = it.next();
        assertTrue(it.hasNext());
        assertEquals(3, value);

        value = it.next();
        assertTrue(it.hasNext());
        assertEquals(5, value);

        value = it.next();
        assertEquals(6, value);
        assertFalse(it.hasNext());


    }

}
