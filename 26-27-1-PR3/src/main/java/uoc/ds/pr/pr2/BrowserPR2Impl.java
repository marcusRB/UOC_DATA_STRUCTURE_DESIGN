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
    public void addBookmark(String userId, String title, String url, String path) throws UserProfileNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        userAccount.addBookmark(title, url, path);
    }

    @Override
    public void editConfigurationOption(String coId, String userId, String property, String value) throws UserProfileNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        userAccount.setConfigurationOption(coId, property, value);
    }

    @Override
    public void addExtension(String extensionId, String userId, String name, String packagePath, String version)   throws UserProfileNotFoundException, ExtensionNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        Extension extension = extensionRepository.addOrUpdateExtension(extensionId,name, packagePath, version);

        if (!userAccount.hasExtension(extensionId)) {
            userAccount.addExtension(extension);
        }
    }

    @Override
    public void addCommentToExtension(String extensionId, String userId, String comment) throws ExtensionNotFoundException, UserProfileNotFoundException {
       Extension extension = extensionRepository.getExtensionOrThrow(extensionId);
       UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
       extension.addComment(comment, userAccount);
    }


    @Override
    public void visitWeb(String userId, String url, LocalDateTime dateTime) throws UserProfileNotFoundException, DNSResolverException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);

        DNSEntry dnsEntry = dnsResolver.getDNSEntry(url);
        if (dnsEntry == null) {
            throw new DNSResolverException();
        }

        WebPage webPage = webPageRepository.getWebPage(url);
        if (webPage == null) {
            webPage = user.addVisitToHistory(url, dateTime);
            this.webPageRepository.add(webPage);
        }
        else {
            webPage = user.addVisitToHistory(url, dateTime, webPage);
        }

        user.getNavigationHistory().visit(webPage);

        if (this.mostVisitedWeb == null || webPage.getVisits() > mostVisitedWeb.getVisits()) {
            this.mostVisitedWeb = webPage;
        }
    }

    @Override
    public WebPage backWeb(String userId) throws UserProfileNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userId);
        WebPage webPage =  userAccount.getNavigationHistory().back();

        return webPage;
    }

    @Override
    public WebPage forwardWeb(String userID) throws UserProfileNotFoundException {
        UserProfile userAccount = userAccountRepository.getUserOrThrow(userID);
        WebPage webPage =  userAccount.getNavigationHistory().forward();

        return webPage;
    }

    @Override
    public WebPage getMostVisitedWeb()  throws NoWebPagesFoundException{
        if (mostVisitedWeb == null) {
            throw new NoWebPagesFoundException();
        }
        return mostVisitedWeb;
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