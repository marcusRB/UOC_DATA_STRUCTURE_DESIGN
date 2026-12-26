// src/main/java/uoc/ds/pr/pr3/BrowserImpl.java
package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.pr2.BrowserPR2Impl;
import java.time.LocalDateTime;

public class BrowserImpl extends BrowserPR2Impl implements Browser {

    @Override public void addCertifiedExtension(String id, String name, String dev,
                                                String pkg, String ver) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override
    public void openTab(String userId, String tabId)
            throws UserProfileNotFoundException, TabAlreadyExistsException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        if (user.getTab(tabId) != null) {
            throw new TabAlreadyExistsException();
        }
        user.addTab(new Tab(tabId));
    }

    @Override
    public void closeTab(String userId, String tabId)
            throws UserProfileNotFoundException, TabNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        getTabOrThrow(user, tabId);
        user.removeTab(tabId);
    }

    @Override public void addBookmarkFolder(String userId, String parentPath, String name) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<Bookmark> getBookmarksByFolder(String userId, String folderPath) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public int getVisitsByUserAndPage(String userId, String url) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public void requestDownload(String id, String userId, String url,
                                          String name, int size, Urgency urgency,
                                          LocalDateTime dt) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Download processDownload(String userId) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<Download> getCompletedDownloads(String userId) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<Rating> getRatingsByExtension(String extensionId) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<Extension> getTop10MostRatedExtensions() {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<WebPage> getNextPages(String url) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public WebPage getMostFrequentNextPage(String url) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<WebPage> getSuggestedPages(String url) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public Iterator<WebPage> getPreviousPages(String url) {
        throw new UnsupportedOperationException("TODO");
    }
    @Override public BrowserHelper getHelper() {
        return new BrowserHelperImpl(this);
    }

    @Override public void addWebPage(String url, String title, String domain) throws DNSResolverException {
        throw new UnsupportedOperationException("TODO");
    }

    /** Lets the helper (same package) read a profile without touching protected fields. */
    UserProfile findUser(String userId) {
        return userAccountRepository.getUserAccount(userId);
    }
}
