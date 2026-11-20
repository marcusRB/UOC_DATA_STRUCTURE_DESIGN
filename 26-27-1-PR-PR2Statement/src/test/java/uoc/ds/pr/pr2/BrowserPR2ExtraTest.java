package uoc.ds.pr;

import edu.uoc.ds.traversal.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.pr2.Browser;
import uoc.ds.pr.pr2.BrowserHelper;
import uoc.ds.pr.pr2.BrowserPR2Impl;
import uoc.ds.pr.util.StackLinkedList;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Additional test cases required by the statement. It does NOT touch any
 * provided file under src/test, so checksums.txt keeps validating.
 * It builds its own data (no dependency on FactoryBrowser).
 */
public class BrowserPR2ExtraTest {

    private Browser browser;
    private BrowserHelper helper;

    private static LocalDateTime t(int minute) {
        return LocalDateTime.of(2026, 11, 1, 10, minute);
    }

    @BeforeEach
    public void setUp() {
        browser = new BrowserPR2Impl();
        helper = browser.getHelper();
        browser.addUserProfile("U1", "Ana", "ana", "pw1");
        browser.addUserProfile("U2", "Luis", "luis", "pw2");
        helper.addDNSEntry("a.com", "1.1.1.1");
        helper.addDNSEntry("b.com", "2.2.2.2");
        helper.addDNSEntry("c.com", "3.3.3.3");
    }

    // profiles
    @Test
    public void addUserProfileUpdatesExistingId() {
        assertEquals(2, browser.getTotalUsersAccounts());
        browser.addUserProfile("U1", "Ana M.", "ana2", "new");
        assertEquals(2, browser.getTotalUsersAccounts());
        assertEquals("Ana M.", helper.getUserProfile("U1").getName());
        assertNull(helper.getUserProfile("nope"));
    }

    // bookmarks
    @Test
    public void bookmarkInsertUpdateAndErrors() throws Exception {
        assertThrows(NoBookmarksFoundException.class, () -> browser.getAllBookmarksByUser("U1"));
        assertThrows(UserProfileNotFoundException.class,
                () -> browser.addBookmark("X", "t", "http://a.com", "/"));
        browser.addBookmark("U1", "A", "http://a.com", "/f1");
        browser.addBookmark("U1", "A2", "http://a.com", "/f2");   // same URL -> update
        assertEquals(1, helper.numBookmarksByUser("U1"));
        assertEquals("A2", helper.getBookmark("U1", "http://a.com").getTitle());
        assertEquals("/f2", helper.getBookmark("U1", "http://a.com").getPath());
        Iterator<Bookmark> it = browser.getAllBookmarksByUser("U1");
        assertTrue(it.hasNext());
        assertEquals("A2", it.next().getTitle());
        assertFalse(it.hasNext());
        assertEquals(0, helper.numBookmarksByUser("U2"));      // per-user isolation
    }

    // configuration
    @Test
    public void configurationInsertAndUpdate() throws Exception {
        browser.editConfigurationOption("c1", "U1", "theme", "dark");
        browser.editConfigurationOption("c1", "U1", "theme", "light");
        browser.editConfigurationOption("c2", "U1", "lang", "es");
        assertEquals(2, helper.numConfigurationOptionsByUser("U1"));
        assertEquals("light", helper.getConfigurationOption("U1", "c1").getValue());
        assertNull(helper.getConfigurationOption("U1", "zz"));
        assertThrows(UserProfileNotFoundException.class,
                () -> browser.editConfigurationOption("c1", "X", "p", "v"));
    }

    // extensions & comments
    @Test
    public void extensionsAndComments() throws Exception {
        browser.addExtension("E1", "U1", "Translate", "/pkg", "1.0");
        browser.addExtension("E1", "U1", "Translate", "/pkg", "2.0");  // update
        browser.addExtension("E2", "U2", "Dark", "/pkg2", "1.0");
        assertEquals(2, helper.numExtensions());
        assertEquals(1, helper.numExtensionsByUser("U1"));
        assertEquals("2.0", helper.getExtension("E1").getVersion());
        assertThrows(UserProfileNotFoundException.class,
                () -> browser.addExtension("E3", "X", "n", "p", "v"));

        browser.addCommentToExtension("E1", "U2", "nice");
        browser.addCommentToExtension("E1", "U1", "thanks");
        assertEquals(2, helper.numCommentsByExtension("E1"));
        assertEquals(0, helper.numCommentsByExtension("unknown"));
        assertThrows(ExtensionNotFoundException.class,
                () -> browser.addCommentToExtension("nope", "U1", "x"));
        assertThrows(UserProfileNotFoundException.class,
                () -> browser.addCommentToExtension("E1", "X", "x"));
    }

    // visit / DNS / history
    @Test
    public void visitRequiresUserAndDns() throws Exception {
        assertThrows(UserProfileNotFoundException.class,
                () -> browser.visitWeb("X", "https://a.com/p", t(0)));
        assertThrows(DNSResolverException.class,
                () -> browser.visitWeb("U1", "https://unknown.com/p", t(0)));
        assertEquals(0, helper.numHistoryByUser("U1"));
        assertThrows(NoHistoryFoundException.class, () -> browser.getHistoryWebsByUser("U1"));
        assertNull(helper.getLastVisitedWeb("U1"));
        assertEquals(3, helper.numDNSEntries());
    }

    @Test
    public void historyKeepsVisitOrder() throws Exception {
        browser.visitWeb("U1", "https://a.com/1", t(1));
        browser.visitWeb("U1", "https://b.com:8080/2?x=1", t(2));
        browser.visitWeb("U1", "https://a.com/1", t(3));
        assertEquals(3, helper.numHistoryByUser("U1"));
        assertEquals("https://a.com/1", helper.getLastVisitedWeb("U1"));
        Iterator<HistoryWebPage> it = browser.getHistoryWebsByUser("U1");
        assertEquals(t(1), it.next().getDateTime());
        assertEquals(t(2), it.next().getDateTime());
        assertEquals(t(3), it.next().getDateTime());
        assertFalse(it.hasNext());
    }

    @Test
    public void historyIsSortedByDateEvenIfVisitsArriveOutOfOrder() throws Exception {
        browser.visitWeb("U1", "https://a.com/1", t(30));
        browser.visitWeb("U1", "https://b.com/2", t(10));
        browser.visitWeb("U1", "https://c.com/3", t(20));
        Iterator<HistoryWebPage> it = browser.getHistoryWebsByUser("U1");
        assertEquals(t(10), it.next().getDateTime());
        assertEquals(t(20), it.next().getDateTime());
        assertEquals(t(30), it.next().getDateTime());
        assertEquals("https://a.com/1", helper.getLastVisitedWeb("U1")); // latest date
    }

    // back / forward (sequence of PEC1 apartado 2.c)
    @Test
    public void backForwardSequenceOfPec1() throws Exception {
        assertNull(browser.backWeb("U1"));
        assertNull(browser.forwardWeb("U1"));
        browser.visitWeb("U1", "https://a.com/A", t(1));
        browser.visitWeb("U1", "https://b.com/B", t(2));
        assertEquals("https://a.com/A", browser.backWeb("U1").getUrl());
        browser.visitWeb("U1", "https://c.com/C", t(3));
        assertEquals("https://a.com/A", browser.backWeb("U1").getUrl());
        assertEquals("https://c.com/C", browser.forwardWeb("U1").getUrl());
        assertEquals("https://c.com/C", helper.getCurrentWeb("U1").getUrl());
        // Visiting C discarded the forward stack (same rule as NavigationHistoryTest).
        assertNull(browser.forwardWeb("U1"));
        assertEquals("https://a.com/A", browser.backWeb("U1").getUrl());
        assertNull(browser.backWeb("U1"));                       // nothing before A
        assertThrows(UserProfileNotFoundException.class, () -> browser.backWeb("X"));
        assertNull(helper.getCurrentWeb("X"));
    }

    // most visited
    @Test
    public void mostVisitedByUserAndGlobal() throws Exception {
        assertThrows(NoWebPagesFoundException.class, () -> browser.getMostVisitedWeb());
        assertThrows(NoWebPagesFoundException.class, () -> browser.getMostVisitedWebByUser("U1"));
        assertThrows(UserProfileNotFoundException.class, () -> browser.getMostVisitedWebByUser("X"));

        browser.visitWeb("U1", "https://a.com/1", t(1));
        browser.visitWeb("U1", "https://b.com/2", t(2));
        browser.visitWeb("U1", "https://b.com/2", t(3));
        assertEquals("https://b.com/2", browser.getMostVisitedWebByUser("U1").getUrl());
        assertEquals("https://b.com/2", browser.getMostVisitedWeb().getUrl());

        // U2 pushes a.com/1 to 3 visits in total (global), still 1 for U1
        browser.visitWeb("U2", "https://a.com/1", t(4));
        browser.visitWeb("U2", "https://a.com/1", t(5));
        assertEquals("https://a.com/1", browser.getMostVisitedWeb().getUrl());
        assertEquals("https://b.com/2", browser.getMostVisitedWebByUser("U1").getUrl());
        assertEquals("https://a.com/1", browser.getMostVisitedWebByUser("U2").getUrl());
    }

    // StackLinkedList (LIFO contract of module 3)
    @Test
    public void stackLinkedListIsLifo() {
        StackLinkedList<Integer> s = new StackLinkedList<>();
        assertTrue(s.isEmpty());
        s.push(1); s.push(2); s.push(3);
        assertEquals(3, s.size());
        assertEquals(3, s.peek().intValue());
        assertEquals(3, s.pop().intValue());
        assertEquals(2, s.pop().intValue());
        assertEquals(1, s.pop().intValue());
        assertTrue(s.isEmpty());
        assertThrows(edu.uoc.ds.exceptions.EmptyContainerException.class, s::pop);
    }
}
