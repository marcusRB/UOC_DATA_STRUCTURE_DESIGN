package uoc.ds.pr.util;

import edu.uoc.ds.traversal.Iterator;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BrowserHelperTest {

    public static <T> void assertIterable(Iterator<T> it,
                                             Function<T, String> idExtractor,
                                             String... expectedValues) {
        int i = 0;
        while (it.hasNext()) {
            assertTrue(i < expectedValues.length, "Iterator returned more elements than expected");
            assertEquals(expectedValues[i], idExtractor.apply(it.next()));
            i++;
        }
        assertEquals(expectedValues.length, i, "Iterator returned fewer elements than expected");
    }

}
