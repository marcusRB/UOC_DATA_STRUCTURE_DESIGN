package edu.uoc.ds.adt;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class PRA1UtilsTest {

    PR1Queue original;

    @Before
    public void setUp() {
        original = new PR1Queue();
        original.add(1);
        original.add(2);
        original.add(3);
    }

    @After
    public void release() {
        original = null;
    }

    @Test
    public void reverseQueueTest() {
        PR1Queue reversed = PR1Utils.reverseQueue(original);

        assertEquals(Integer.valueOf(3), reversed.poll());
        assertEquals(Integer.valueOf(2), reversed.poll());
        assertEquals(Integer.valueOf(1), reversed.poll());
    }
}