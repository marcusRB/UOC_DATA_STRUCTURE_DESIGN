package uoc.ds.pr.util;

import edu.uoc.ds.traversal.Iterator;
import edu.uoc.ds.traversal.IteratorTraversalImpl;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uoc.ds.pr.exceptions.BookmarkNotFoundException;
import uoc.ds.pr.exceptions.UserProfileNotFoundException;
import uoc.ds.pr.model.Bookmark;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Bookmark Directory Unit Tests")
public class BookmarkTreeTest {
    BookmarkTree bookmarkDirectory;

    @BeforeEach
    void setUp() {
        this.bookmarkDirectory = new BookmarkTree();
    }


    @Test
    @DisplayName("Should add and retrieve bookmarks by path and iterate over folder bookmarks and all bookmarks")
    void testBookmarkTree() throws Exception {
        BookmarkTree bookmarkDirectory = new BookmarkTree("/");

        String workDir = bookmarkDirectory.getWorkDir();
        Assert.assertEquals("/", workDir);

        bookmarkDirectory.createdFolder("/tmp/Travel", "Austria");

        assertTrue(bookmarkDirectory.exists("/tmp/Travel/Austria"),
                "A path with folder should exist");


        Bookmark parisGuide = new Bookmark("Paris Guide", "https://www.paris.fr", "/Travel/Europe/fr/");
        Bookmark visitLondon = new Bookmark("Visit London", "https://www.london.gov.uk", "/Travel/Europe/uk");
        Bookmark romeTourism = new Bookmark("Rome Tourism", "https://www.turismoroma.it", "/Travel/Europe/Italy");
        Bookmark torinoTourism = new Bookmark("Torino Tourism", "https://www.turismotorino.it", "/Travel/Europe/Italy");
        Bookmark milanoTourism = new Bookmark("Milano Tourism", "https://www.turismilano.it", "/Travel/Europe/Italy");
        Bookmark berlinOfficial = new Bookmark("Berlin Official", "https://www.berlin.de", "/Travel/Europe/Germany");
        Bookmark madridDestino = new Bookmark("Madrid Destino", "https://www.esmadrid.com", "/Travel/Europe/Spain");

        bookmarkDirectory.newBookMark(parisGuide);

        Bookmark bookmarkParis = bookmarkDirectory.getBookmark("/Travel/Europe/fr", "Paris Guide");
        assertEquals("https://www.paris.fr", bookmarkParis.getUrl());

        bookmarkDirectory.newBookMark(visitLondon);
        Bookmark bookmarkLondon = bookmarkDirectory.getBookmark("/Travel/Europe/uk", "Visit London");
        assertEquals("https://www.london.gov.uk", bookmarkLondon.getUrl());

        bookmarkDirectory.newBookMark(romeTourism);
        Bookmark bookmacrkRome = bookmarkDirectory.getBookmark("/Travel/Europe/Italy", "Rome Tourism");
        assertEquals("https://www.turismoroma.it", bookmacrkRome.getUrl());

        bookmarkDirectory.newBookMark(torinoTourism);
        Bookmark bookmarkTorino = bookmarkDirectory.getBookmark("/Travel/Europe/Italy", "Torino Tourism");
        assertEquals("https://www.turismotorino.it", bookmarkTorino.getUrl());

        bookmarkDirectory.newBookMark(milanoTourism);
        Bookmark bookmarkMilano = bookmarkDirectory.getBookmark("/Travel/Europe/Italy", "Milano Tourism");
        assertEquals("https://www.turismilano.it", bookmarkMilano.getUrl());

        bookmarkDirectory.newBookMark(berlinOfficial);
        Bookmark bookmarkBerlin = bookmarkDirectory.getBookmark("/Travel/Europe/Germany", "Berlin Official");
        assertEquals("https://www.berlin.de", bookmarkBerlin.getUrl());

        bookmarkDirectory.newBookMark(madridDestino);
        Bookmark bookmarkMadrid = bookmarkDirectory.getBookmark("/Travel/Europe/Spain", "Madrid Destino");
        assertEquals("https://www.esmadrid.com", bookmarkMadrid.getUrl());

        Iterator<Bookmark> it = bookmarkDirectory.getBookmarks("/Travel/Europe/Italy");
        assertTrue(it.hasNext());

        Bookmark bookmark = it.next();
        assertTrue(it.hasNext());
        assertEquals("Rome Tourism", bookmark.getName());

        bookmark = it.next();
        assertTrue(it.hasNext());
        assertEquals("Torino Tourism", bookmark.getName());

        assertTrue(it.hasNext());
        bookmark = it.next();
        assertEquals("Milano Tourism", bookmark.getName());

        assertFalse(it.hasNext());

        assertThrows(BookmarkNotFoundException.class, () -> {
            bookmarkDirectory.getBookmarks("/Travel/xxxx/Italy");
        }, "Should throw BookmarkNotFoundException when the path does not exist");


        assertFalse(bookmarkDirectory.exists("/Travel/xxxx/Italy"),
                "A path folder should not exist");

        assertTrue(bookmarkDirectory.exists("/Travel/Europe/Germany"),
                "The Germany folder inside Europe should exist");


        String[][] expectedBookmarks = {
                {"Paris Guide", "/Travel/Europe/fr/"},
                {"Visit London", "/Travel/Europe/uk"},
                {"Rome Tourism", "/Travel/Europe/Italy"},
                {"Torino Tourism", "/Travel/Europe/Italy"},
                {"Milano Tourism", "/Travel/Europe/Italy"},
                {"Berlin Official", "/Travel/Europe/Germany"},
                {"Madrid Destino", "/Travel/Europe/Spain"}
        };
        Iterator<Bookmark> itAllMBookmarks = bookmarkDirectory.getAllBookmarks();

        int i = 0;
        Bookmark bookmarkAux = null;
        while (itAllMBookmarks.hasNext()) {
            bookmarkAux = itAllMBookmarks.next();
            assertEquals(expectedBookmarks[i][0], bookmarkAux.getName());
            assertEquals(expectedBookmarks[i][1], bookmarkAux.getPath());
            i++;
        }

        assertEquals(18, bookmarkDirectory.size());
        assertEquals(7, bookmarkDirectory.numBookmarks());
    }
}
