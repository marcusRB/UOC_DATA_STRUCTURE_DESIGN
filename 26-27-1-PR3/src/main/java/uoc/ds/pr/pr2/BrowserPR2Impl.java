package uoc.ds.pr.pr2;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.repository.linear.*;
import uoc.ds.pr.util.DNSResolver;

import java.time.LocalDateTime;

public class BrowserPR2Impl implements Browser {

    protected UserProfileRepository userAccountRepository;
    protected ExtensionRepository extensionRepository;
    protected WebPageRepository webPageRepository;
    protected WebPage mostVisitedWeb;
    protected DNSResolver dnsResolver;

    public BrowserPR2Impl() {
        this.userAccountRepository = new UserProfileRepository();
        this.extensionRepository = new ExtensionRepository();
        this.mostVisitedWeb = null;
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
        // TODO: throw FolderNotFoundException if the path does not exist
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
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void rateExtension(String userId, String extensionId, Score score, String comment, LocalDateTime date)
            throws ExtensionNotFoundException, UserProfileNotFoundException, DuplicateRatingException {
        throw new UnsupportedOperationException("TODO");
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
        user.addVisitToHistory(url, dateTime, webPage);
        tab.getNavigationHistory().visit(webPage);
        // TODO: per-user visit counter and top-10 vector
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

    protected Tab getTabOrThrow(UserProfile user, String tabId) throws TabNotFoundException {
        Tab tab = user.getTab(tabId);
        if (tab == null) {
            throw new TabNotFoundException();
        }
        return tab;
    }

    @Override
    public Iterator<WebPage> getTop10MostVisitedWebs() throws NoWebPagesFoundException {
        throw new UnsupportedOperationException("TODO");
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