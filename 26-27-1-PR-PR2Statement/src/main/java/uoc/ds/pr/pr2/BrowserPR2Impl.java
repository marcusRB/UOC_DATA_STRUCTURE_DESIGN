package uoc.ds.pr.pr2;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.util.DNSResolver;

import java.time.LocalDateTime;

/**
 * Implementation of the Browser TAD following the PEC1
 * (apartado 2.d / Ejercicio 4) with DSLib structures only (no java.util
 * collections, checked by ArchitectureTest):
 *
 * <pre>
 *  user profiles ............ static vector  UserProfile[MAX_USERS_ACCOUNTS]
 *  number of profiles ....... int
 *  most visited (all users) . WebPage pointer + counter
 *  extensions (global) ...... LinkedList<Extension>   [ADDED, see readme]
 *  DNS table ................ DNSResolver             [ADDED, see readme]
 *  per-user structures ...... inside {@link UserProfile}
 * </pre>
 */
public class BrowserPR2Impl implements Browser, BrowserHelper {

    private final UserProfile[] users;
    private int numUsers;

    /** global list of extensions: needed by getExtension / numExtensions /
     *  addCommentToExtension, which receive only the extension id (no user). */
    private final LinkedList<Extension> extensions;

    /** DNS table required by visitWeb. */
    private final DNSResolver dnsResolver;

    // PEC1: "página más visitada entre todos los usuarios" = pointer.
    private WebPage mostVisitedWeb;
    private int mostVisitedCount;

    public BrowserPR2Impl() {
        users = new UserProfile[MAX_USERS_ACCOUNTS];
        numUsers = 0;
        extensions = new LinkedList<>();
        dnsResolver = new DNSResolver();
        mostVisitedWeb = null;
        mostVisitedCount = 0;
    }

    // private

    /** Sequential search in the static vector. O(U). */
    private UserProfile findUser(String userId) {
        for (int i = 0; i < numUsers; i++)
            if (users[i].getId().equals(userId)) return users[i];
        return null;
    }

    /** Same search, but raising the exception required by the contract. */
    private UserProfile findUserOrThrow(String userId) throws UserProfileNotFoundException {
        UserProfile u = findUser(userId);
        if (u == null) throw new UserProfileNotFoundException("User not found: " + userId);
        return u;
    }

    /** Sequential search in the global extension list. O(E). */
    private Extension findExtension(String extensionId) {
        Iterator<Extension> it = extensions.values();
        while (it.hasNext()) {
            Extension e = it.next();
            if (e.getExtensionId().equals(extensionId)) return e;
        }
        return null;
    }

    /**
     * Global most-visited update (PEC1 Ejercicio 3.a, "O(U x UH)").
     * Only the URL just visited can have increased its total, so it is
     * enough to add its per-user counters and compare with the current max.
     */
    private void updateGlobalMostVisited(String url) {
        int total = 0;
        for (int i = 0; i < numUsers; i++)
            total += users[i].countVisits(url);
        if (mostVisitedWeb == null || total > mostVisitedCount) {
            mostVisitedWeb = new WebPage(url, total);      // total visits of all users
            mostVisitedCount = total;
        }
    }

    // Browser API

    /** PEC1 op.1. Cost O(U). */
    @Override
    public void addUserProfile(String userId, String name, String user, String pass) {
        UserProfile u = findUser(userId);
        if (u != null) {
            u.update(name, user, pass);                 // existing id -> update
        } else {
            if (numUsers == MAX_USERS_ACCOUNTS)
                throw new IllegalStateException("Maximum number of user profiles reached");
            users[numUsers++] = new UserProfile(userId, name, user, pass);
        }
    }

    /** PEC1 op.2. Cost O(U + UM). */
    @Override
    public void addBookmark(String userId, String title, String url, String path)
            throws UserProfileNotFoundException {
        findUserOrThrow(userId).addOrUpdateBookmark(title, url, path);
    }

    /** PEC1 op.3. Cost O(U + UC). */
    @Override
    public void editConfigurationOption(String coId, String userId, String property, String value)
            throws UserProfileNotFoundException {
        findUserOrThrow(userId).editConfigurationOption(coId, property, value);
    }

    /**
     * PEC1 op.4. Cost O(U + E).
     * New id -> extension added to the global list and to the user's list.
     * Existing id -> its data is updated (no new element).
     * ExtensionNotFoundException is declared by the interface but this
     * operation never needs it: an unknown extension is simply created.
     */
    @Override
    public void addExtension(String extensionId, String userId, String name,
                             String packagePath, String version)
            throws UserProfileNotFoundException, ExtensionNotFoundException {
        UserProfile u = findUserOrThrow(userId);
        Extension e = findExtension(extensionId);
        if (e == null) {
            e = new Extension(extensionId, userId, name, packagePath, version);
            extensions.insertEnd(e);
            u.addExtension(e);
        } else {
            e.update(userId, name, packagePath, version);
        }
    }

    /** PEC1 op.5. Cost O(E + U). Extension is checked first, then the user. */
    @Override
    public void addCommentToExtension(String extensionId, String userId, String comment)
            throws ExtensionNotFoundException, UserProfileNotFoundException {
        Extension e = findExtension(extensionId);
        if (e == null) throw new ExtensionNotFoundException("Extension not found: " + extensionId);
        findUserOrThrow(userId);
        e.addComment(new Comment(userId, comment));
    }

    /**
     * PEC1 op.6. Cost O(U + D + UH + U*UH).
     * Order of checks: user, then DNS (host of the URL must be registered).
     */
    @Override
    public void visitWeb(String userId, String url, LocalDateTime dateTime)
            throws UserProfileNotFoundException, DNSResolverException {
        UserProfile u = findUserOrThrow(userId);
        dnsResolver.resolve(DNSResolver.extractHost(url));
        u.registerVisit(url, dateTime);
        updateGlobalMostVisited(url);
    }

    /** PEC1 op.7. Returns null when there is no previous page. Cost O(U). */
    @Override
    public WebPage backWeb(String userId) throws UserProfileNotFoundException {
        return findUserOrThrow(userId).back();
    }

    /** PEC1 op.8. Returns null when there is no page to go forward to. Cost O(U). */
    @Override
    public WebPage forwardWeb(String userId) throws UserProfileNotFoundException {
        return findUserOrThrow(userId).forward();
    }

    /** PEC1 op.9. Cost O(1): answer kept in a pointer. */
    @Override
    public WebPage getMostVisitedWeb() throws NoWebPagesFoundException {
        if (mostVisitedWeb == null) throw new NoWebPagesFoundException();
        return mostVisitedWeb;
    }

    /** PEC1 op.10. Cost O(U). */
    @Override
    public WebPage getMostVisitedWebByUser(String userId)
            throws UserProfileNotFoundException, NoWebPagesFoundException {
        WebPage p = findUserOrThrow(userId).getMostVisitedWeb();
        if (p == null) throw new NoWebPagesFoundException();
        return p;
    }

    /** PEC1 op.11. Cost O(U). */
    @Override
    public Iterator<HistoryWebPage> getHistoryWebsByUser(String userId)
            throws UserProfileNotFoundException, NoHistoryFoundException {
        UserProfile u = findUserOrThrow(userId);
        if (u.numHistory() == 0) throw new NoHistoryFoundException();
        return u.history();
    }

    /** PEC1 op.12. Cost O(U). */
    @Override
    public Iterator<Bookmark> getAllBookmarksByUser(String userId)
            throws UserProfileNotFoundException, NoBookmarksFoundException {
        UserProfile u = findUserOrThrow(userId);
        if (u.numBookmarks() == 0) throw new NoBookmarksFoundException();
        return u.bookmarks();
    }

    /** PEC1 op.13. Cost O(1). */
    @Override
    public int getTotalUsersAccounts() {
        return numUsers;
    }

    @Override
    public BrowserHelper getHelper() {
        return this;
    }

    // BrowserHelper API

    @Override
    public UserProfile getUserProfile(String id) {
        return findUser(id);
    }

    @Override
    public int numUserProfiles() {
        return numUsers;
    }

    @Override
    public int numBookmarksByUser(String id) {
        return findUser(id).numBookmarks();
    }

    @Override
    public Bookmark getBookmark(String id, String url) {
        return findUser(id).getBookmark(url);
    }

    @Override
    public ConfigurationOption getConfigurationOption(String userId, String co) {
        return findUser(userId).getConfigurationOption(co);
    }

    @Override
    public int numConfigurationOptionsByUser(String userId) {
        return findUser(userId).numConfigurations();
    }

    @Override
    public int numExtensions() {
        return extensions.size();
    }

    @Override
    public int numExtensionsByUser(String userId) {
        return findUser(userId).numExtensions();
    }

    @Override
    public Extension getExtension(String extensionId) {
        return findExtension(extensionId);
    }

    @Override
    public int numCommentsByExtension(String extensionId) {
        Extension e = findExtension(extensionId);
        return e == null ? 0 : e.numComments();
    }

    @Override
    public int numHistoryByUser(String userId) {
        UserProfile u = findUser(userId);
        return u == null ? 0 : u.numHistory();
    }

    @Override
    public String getLastVisitedWeb(String userId) {
        UserProfile u = findUser(userId);
        if (u == null || u.getLastHistory() == null) return null;
        return u.getLastHistory().getUrl();
    }

    @Override
    public WebPage getCurrentWeb(String userId) {
        UserProfile u = findUser(userId);
        return u == null ? null : u.getCurrentWeb();
    }

    @Override
    public void addDNSEntry(String host, String ip) {
        dnsResolver.add(new DNSEntry(host, ip));
    }

    @Override
    public int numDNSEntries() {
        return dnsResolver.numEntries();
    }
}
