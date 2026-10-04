package edu.uoc.ds.adt;

import edu.uoc.ds.adt.sequential.Queue;
import edu.uoc.ds.traversal.Iterator;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.junit.Assert.assertTrue;

public class PR1QueueTest {
    PR1Queue pr1q;

    private void fillQueue() {
        for (char i = 0; i < 9; i++) {
            pr1q.add(Integer.valueOf(i));

        }
    }
    @Before
    public void setUp() {
        this.pr1q = new PR1Queue();

        assertNotNull(this.pr1q.getQueue());
        fillQueue();
    }

    @After
    public void release() {
        this.pr1q = null;
    }


    @org.junit.Test
    public void queueTest() {
        assertEquals(this.pr1q.CAPACITY-1, this.pr1q.getQueue().size());
        Assert.assertEquals(Integer.valueOf(0), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(1), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(2), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(3), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(4), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(5), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(6), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(7), pr1q.poll());
        Assert.assertEquals(Integer.valueOf(8), pr1q.poll());
        assertEquals(0, this.pr1q.getQueue().size());
    }

    @Test
    public void queueTest2() {

        Queue<Integer> queue = pr1q.getQueue();
        Iterator<Integer> it = queue.values();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(0), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(4), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(5), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(6), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(7), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(8), it.next());

    }

}
