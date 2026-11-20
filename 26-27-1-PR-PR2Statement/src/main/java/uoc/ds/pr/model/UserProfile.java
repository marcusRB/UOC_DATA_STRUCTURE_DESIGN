package uoc.ds.pr.model;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.pr2.Browser;
import uoc.ds.pr.pr2.NavigationHistory;
import uoc.ds.pr.util.OrderedLinkedList;

import java.time.LocalDateTime;

/**
 * User profile. Holds, per user, every structure chosen in the
 * PEC1 solution (apartado 2.d and Ejercicio 4):
 * <ul>
 *   <li>history           -> OrderedLinkedList (sorted by access date, as in PEC1)</li>
 *   <li>bookmarks         -> LinkedList</li>
 *   <li>configuration     -> static vector (ConfigurationOption[]), size known</li>
 *   <li>extensions        -> LinkedList</li>
 *   <li>back / forward    -> NavigationHistory (two StackLinkedList + current page)</li>
 *   <li>most visited page -> a pointer (WebPage) + its counter</li>
 * </ul>
 */
public class UserProfile {

    private final String id;
    private String name;
    private String user;
    private String pass;

    private final OrderedLinkedList<HistoryWebPage> history;
    private HistoryWebPage lastHistory;              // most recent visit, O(1) access
    private final LinkedList<Bookmark> bookmarks;
    private final ConfigurationOption[] configurations;
    private int numConfigurations;
    private final LinkedList<Extension> extensions;

    private final NavigationHistory navigation;

    private WebPage mostVisitedWeb;
    private int mostVisitedCount;

    public UserProfile(String id, String name, String user, String pass) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.pass = pass;
        this.history = new OrderedLinkedList<>();
        this.bookmarks = new LinkedList<>();
        this.configurations = new ConfigurationOption[Browser.MAX_CONFIGURATIONS];
        this.numConfigurations = 0;
        this.extensions = new LinkedList<>();
        this.navigation = new NavigationHistory();
    }

    public String getId()   { return id; }
    public String getName() { return name; }
    public String getUser() { return user; }
    public String getPass() { return pass; }

    /** PEC1 op. 1: an existing profile only gets its data updated. */
    public void update(String name, String user, String pass) {
        this.name = name;
        this.user = user;
        this.pass = pass;
    }

    // bookmarks

    /** Linear search by URL: O(UM). */
    public Bookmark getBookmark(String url) {
        Iterator<Bookmark> it = bookmarks.values();
        while (it.hasNext()) {
            Bookmark b = it.next();
            if (b.getUrl().equals(url)) return b;
        }
        return null;
    }

    /** PEC1 op. 2: new URL -> insert; existing URL -> update. O(UM). */
    public void addOrUpdateBookmark(String title, String url, String path) {
        Bookmark b = getBookmark(url);
        if (b == null) bookmarks.insertEnd(new Bookmark(title, url, path));
        else b.update(title, path);
    }

    public int numBookmarks()              { return bookmarks.size(); }
    public Iterator<Bookmark> bookmarks()  { return bookmarks.values(); }

    // configuration

    /** Linear search in the static vector: O(UC). */
    public ConfigurationOption getConfigurationOption(String coId) {
        for (int i = 0; i < numConfigurations; i++)
            if (configurations[i].getId().equals(coId)) return configurations[i];
        return null;
    }

    /** PEC1 op. 3: update the option; if it is not there yet, it is created. */
    public void editConfigurationOption(String coId, String property, String value) {
        ConfigurationOption co = getConfigurationOption(coId);
        if (co != null) {
            co.update(property, value);
        } else {
            if (numConfigurations == configurations.length)
                throw new IllegalStateException("Maximum number of configuration options reached");
            configurations[numConfigurations++] = new ConfigurationOption(coId, property, value);
        }
    }

    public int numConfigurations() { return numConfigurations; }

    // extensions

    public void addExtension(Extension e)  { extensions.insertEnd(e); }
    public int numExtensions()             { return extensions.size(); }

    // history & navigation

    /**
     * PEC1 op. 6 (algorithm of Ejercicio 3.a). Costs:
     * ordered insert into history O(1)/O(UH) + navigation O(1) + recount O(UH).
     *
     * @return the new history entry
     */
    public HistoryWebPage registerVisit(String url, LocalDateTime dateTime) {
        WebPage page = new WebPage(url);
        HistoryWebPage h = new HistoryWebPage(page, dateTime);
        history.insertOrdered(h);                    // ordered insertion by date
        if (lastHistory == null || h.compareTo(lastHistory) >= 0) lastHistory = h;

        // Back/forward structure (PEC1 2.b), delegated to NavigationHistory.
        navigation.visit(page);

        // Most visited page of this user: only the visited URL can have
        // increased its counter, so one recount is enough. O(UH).
        int count = countVisits(url);
        if (mostVisitedWeb == null || count > mostVisitedCount) {
            mostVisitedWeb = new WebPage(url, count);
            mostVisitedCount = count;
        }
        return h;
    }

    /** Number of history entries with that URL. O(UH). */
    public int countVisits(String url) {
        int n = 0;
        Iterator<HistoryWebPage> it = history.values();
        while (it.hasNext())
            if (it.next().getUrl().equals(url)) n++;
        return n;
    }

    /** Button "back" (null if there is no previous page). */
    public WebPage back()                        { return navigation.back(); }

    /** Button "forward" (null if there is nothing to go forward to). */
    public WebPage forward()                     { return navigation.forward(); }

    public WebPage getCurrentWeb()               { return navigation.getCurrentPage(); }
    public WebPage getMostVisitedWeb()           { return mostVisitedWeb; }
    public int numHistory()                      { return history.size(); }
    public Iterator<HistoryWebPage> history()    { return history.values(); }
    public HistoryWebPage getLastHistory()       { return lastHistory; }
}
