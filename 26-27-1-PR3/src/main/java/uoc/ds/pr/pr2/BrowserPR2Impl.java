package uoc.ds.pr.pr2;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.repository.linear.*;
import uoc.ds.pr.util.DNSResolver;
import uoc.ds.pr.util.OrderedVector;

import java.time.LocalDateTime;

public class BrowserPR2Impl implements Browser {

    protected UserProfileRepository userAccountRepository;
    protected ExtensionRepository extensionRepository;
    protected OrderedVector<Extension> topRatedExtensions;
    protected WebPageRepository webPageRepository;
    protected OrderedVector<WebPage> topVisitedWebs;
    protected DNSResolver dnsResolver;

    public BrowserPR2Impl() {
        this.userAccountRepository = new UserProfileRepository();
        this.extensionRepository = new ExtensionRepository();
        // More ratings first; on a tie, the smaller identifier
        this.topRatedExtensions = new OrderedVector<>(MAX_TOP_RATED_EXTENSIONS, (a, b) -> {
            int byRatings = Integer.compare(a.getNumRatings(), b.getNumRatings());
            return byRatings != 0 ? byRatings : b.getExtensionId().compareTo(a.getExtensionId());
        });
        // More visits first; on a tie, alphabetical URL
        this.topVisitedWebs = new OrderedVector<>(MAX_TOP_VISITED_WEBS, (a, b) -> {
            int byVisits = Integer.compare(a.getVisits(), b.getVisits());
            return byVisits != 0 ? byVisits : b.getUrl().compareTo(a.getUrl());
        });
        this.webPageRepository = new WebPageRepository();
        this.dnsResolver = new DNSResolver();
    }

    @Override
    public void addUserProfile(String userId, String name, String user, String pass) {
        userAccountRepository.addOrUpdateUserAccount(userId, name, user, pass);
    }

    @Override
    public void addBookmark(String userId, String title, String url, String path)
            throws UserProfileNotFoundException, FolderNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        if (!userAccount.getBookmarkTree().exists(path)) {
            throw new FolderNotFoundException();
        }
        userAccount.addBookmark(title, url, path);
    }

    @Override
    public void editConfigurationOption(String coId, String userId, String property, String value) throws UserProfileNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        userAccount.setConfigurationOption(coId, property, value);
    }

    @Override
    public void installExtension(String userId, String extensionId) throws UserProfileNotFoundException,
            ExtensionNotFoundException, ExtensionAlreadyInstalledException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        Extension extension = extensionRepository.getExtensionOrThrow(extensionId);
        if (user.hasExtension(extensionId)) {
            throw new ExtensionAlreadyInstalledException();
        }
        user.addExtension(extension);
    }

    @Override
    public void rateExtension(String userId, String extensionId, Score score, String comment, LocalDateTime date)
            throws ExtensionNotFoundException, UserProfileNotFoundException, DuplicateRatingException {
        // The tests expect this order, and let users rate extensions they have not installed
        Extension extension = extensionRepository.getExtensionOrThrow(extensionId);
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        if (user.hasRated(extensionId)) {
            throw new DuplicateRatingException();
        }
        extension.addRating(new Rating(user, score, comment, date));
        user.addRatedExtension(extensionId);
        topRatedExtensions.update(extension);
    }

    @Override
    public void visitWeb(String userId, String tabId, String url, LocalDateTime dateTime)
            throws UserProfileNotFoundException, WebPageNotFoundException, TabNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        Tab tab = getTabOrThrow(user, tabId);
        WebPage webPage = webPageRepository.getWebPage(url);
        if (webPage == null) {
            throw new WebPageNotFoundException();
        }
        WebPage previous = tab.getCurrentPage();
        user.addVisitToHistory(webPage, dateTime);
        tab.getNavigationHistory().visit(webPage);
        topVisitedWebs.update(webPage);
        if (previous != null) {
            registerTransition(previous, webPage);
        }
    }

    @Override
    public WebPage backWeb(String userId, String tabId) throws UserProfileNotFoundException, TabNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        return getTabOrThrow(user, tabId).getNavigationHistory().back();
    }

    @Override
    public WebPage forwardWeb(String userId, String tabId) throws UserProfileNotFoundException, TabNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        return getTabOrThrow(user, tabId).getNavigationHistory().forward();
    }

    /** Hook for the PR3 transition graph. */
    protected void registerTransition(WebPage from, WebPage to) {
    }

    protected Tab getTabOrThrow(UserProfile user, String tabId) throws TabNotFoundException {
        Tab tab = user.getTab(tabId);
        if (tab == null) {
            throw new TabNotFoundException();
        }
        return tab;
    }

    @Override
    public Iterator<WebPage> getTop10MostVisitedWebs() throws NoWebPagesFoundException {
        if (topVisitedWebs.isEmpty()) {
            throw new NoWebPagesFoundException();
        }
        return topVisitedWebs.values();
    }

    @Override
    public WebPage getMostVisitedWebByUser(String userId) throws UserProfileNotFoundException, NoWebPagesFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        WebPage webPage = user.getMostVisitedWeb();
        if (webPage == null) {
            throw new NoWebPagesFoundException();
        }
        return webPage;
    }

    @Override

    public Iterator<HistoryWebPage> getHistoryWebsByUser(String userId) throws UserProfileNotFoundException, NoHistoryFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        Iterator<HistoryWebPage> it = user.getHistoryIterator();
        if (it == null || !it.hasNext()) {
            throw new NoHistoryFoundException();
        }
        return it;
    }

    @Override
    public Iterator<Bookmark> getAllBookmarksByUser(String userId) throws UserProfileNotFoundException, NoBookmarksFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        Iterator<Bookmark> it = user.getBookmarks();
        if (it == null || !it.hasNext()) {
            throw new NoBookmarksFoundException();
        }
        return it;
    }

    @Override
    public int getTotalUsersAccounts() {
        return userAccountRepository.numUserAccounts();
    }

    @Override
    public BrowserHelper getHelper(){
        return new BrowserHelperImpl(this);
    }

}