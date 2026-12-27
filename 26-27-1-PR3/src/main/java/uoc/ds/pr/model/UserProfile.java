package uoc.ds.pr.model;

import edu.uoc.ds.adt.sequential.*;
import edu.uoc.ds.traversal.Iterator;
import edu.uoc.ds.traversal.Traversal;
import edu.uoc.ds.adt.helpers.Position;
import uoc.ds.pr.pr2.NavigationHistory;
import uoc.ds.pr.util.OrderedLinkedList;
import uoc.ds.pr.util.BookmarkTree;

import java.time.LocalDateTime;

import static uoc.ds.pr.pr2.Browser.MAX_CONFIGURATIONS;

public class UserProfile {
    private String userId;
    private String name;
    private String user;
    private String pass;

    private List<HistoryWebPage> history;
    private Set<WebPage> webPages;
    private final BookmarkTree bookmarks = new BookmarkTree();
    private List<Extension> extensions;

    private ConfigurationOption[] configurations;
    private int numConfigurations;

    private WebPage mostVisitedWeb;
    private NavigationHistory navigationHistory;


    public UserProfile(String userId, String name, String user, String pass) {
        this.userId = userId;
        this.name = name;
        this.user = user;
        this.pass = pass;

        this.history = new OrderedLinkedList<>(); ///LinkedList<>();
        this.webPages = new SetLinkedListImpl<>();
        this.extensions = new LinkedList<>();
        this.mostVisitedWeb = null;
        this.configurations = new ConfigurationOption[MAX_CONFIGURATIONS];
        this.numConfigurations = 0;
        this.navigationHistory = new NavigationHistory();
    }

    // --- PR3 tabs: LinkedList, as in the PEC2 solution
    private final List<Tab> tabs = new LinkedList<>();

    public Tab getTab(String tabId) {
        Iterator<Tab> it = tabs.values();
        while (it.hasNext()) {
            Tab tab = it.next();
            if (tab.getId().equals(tabId)) return tab;
        }
        return null;
    }

    public void addTab(Tab tab) { tabs.insertEnd(tab); }

    public void removeTab(String tabId) {
        Traversal<Tab> t = tabs.positions();
        while (t.hasNext()) {
            Position<Tab> p = t.next();
            if (p.getElem().getId().equals(tabId)) {
                tabs.delete(p);
                return;
            }
        }
    }

    public int numTabs() { return tabs.size(); }
    public Iterator<Tab> tabs() { return tabs.values(); }

    // --- PR3 folders
    public Folder getRootFolder() { return bookmarks.getRootFolder(); }
    public boolean hasEmptyRootFolder() { return bookmarks.size() == 1; }

    // Extensions this user has rated, to reject a second rating
    private final List<String> ratedExtensions = new LinkedList<>();

    public boolean hasRated(String extensionId) {
        Iterator<String> it = ratedExtensions.values();
        while (it.hasNext()) {
            if (it.next().equals(extensionId)) return true;
        }
        return false;
    }

    public void addRatedExtension(String extensionId) { ratedExtensions.insertEnd(extensionId); }

    public void update(String name, String user, String pass) {
        this.name = name;
        this.user = user;
        this.pass = pass;
    }

    public void setConfigurationOption(String coId, String property, String value) {
        ConfigurationOption option = getConfigurationOption(coId);
        if (option != null) {
            option.update(property, value);
        } else if (numConfigurations < configurations.length) {
            configurations[numConfigurations++] = new ConfigurationOption(coId, property, value);
        }
    }

    public ConfigurationOption getConfigurationOption(String coId) {
        for (int i = 0; i < numConfigurations; i++) {
            if (configurations[i].getCoId().equals(coId)) {
                return configurations[i];
            }
        }
        return null;
    }


    public void addBookmark(String title, String url, String path) {
        addBookmark(new Bookmark(title, url, path));
    }

    public void addBookmark(Bookmark bookmark) {
        this.bookmarks.newBookMark(bookmark);
    }

    public BookmarkTree getBookmarkTree() {
        return bookmarks;
    }

    public ConfigurationOption[] getConfigurations() {
        return configurations;
    }

    public int getNumConfigurations() {
        return numConfigurations;
    }

    public Iterator<HistoryWebPage> getHistoryIterator() {
        return this.history.values();
    }

    public Iterator<Bookmark> getBookmarks() {
        return this.bookmarks.getAllBookmarks();
    }

    public WebPage getMostVisitedWeb() {
        return (this.mostVisitedWeb != null) ? this.mostVisitedWeb : null;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public int numBookmarks() {
        return this.bookmarks.numBookmarks();
    }

    public Bookmark getBookmark(String url) {
        return bookmarks.getBookmarkByUrl(url);
    }

    public boolean hasBookmark(String url) {
        return getBookmark(url) != null;
    }

    public int numConfigurationOptions() {
        return this.numConfigurations;
    }

    public void addExtension(Extension extension) {
        this.extensions.insertEnd(extension);
    }

    public int numExtensions() {
        return  this.extensions.size();
    }

    public Extension getExtension(String extensionId) {
        Iterator<Extension> it = extensions.values();
        while (it.hasNext()) {
            Extension extension = it.next();
            if (extension.getExtensionId().equals(extensionId)) {
                return extension;
            }
        }
        return null;
    }
    public boolean hasExtension(String extensionId) {
        return getExtension(extensionId) != null;
    }

    public int numHistory() {
        return this.history.size();
    }

    public WebPage lastVisitWeb() {
        LinkedList<WebPage> l = (LinkedList)this.history;
        return  l.peekLast();
    }

    public WebPage addVisitToHistory(String url, LocalDateTime dateTime) {
        return addVisitToHistory(url, dateTime, null);
    }


        public WebPage addVisitToHistory(String url, LocalDateTime dateTime, WebPage webPage) {
        HistoryWebPage historyWebPage = new HistoryWebPage(url, dateTime);
       // WebPage webPage = getWebPage(url);
        if (webPage == null) {
            webPage = new WebPage(url);
            webPages.add(webPage);
        }

        this.history.insertEnd(historyWebPage);
        webPage.incVisits();


        if (this.mostVisitedWeb == null || webPage.getVisits() > mostVisitedWeb.getVisits()) {
            this.mostVisitedWeb = webPage;
        }

        return webPage;
    }

    public WebPage getWebPage(String url) {
        Iterator<WebPage> it = webPages.values();
        while (it.hasNext()) {
            WebPage webPage = it.next();
            if (webPage.getUrl().equals(url)) {
                return webPage;
            }
        }
        return null;
    }


    public WebPage getCurrentPage() {
        return getNavigationHistory().getCurrentPage();
    }

    public NavigationHistory getNavigationHistory() {
        return navigationHistory;
    }
}