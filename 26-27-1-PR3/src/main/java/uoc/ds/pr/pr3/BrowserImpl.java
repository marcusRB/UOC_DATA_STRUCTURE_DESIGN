// src/main/java/uoc/ds/pr/pr3/BrowserImpl.java
package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.pr2.BrowserPR2Impl;
import java.time.LocalDateTime;

public class BrowserImpl extends BrowserPR2Impl implements Browser {

    @Override
    public void addCertifiedExtension(String extensionId, String name, String developer,
                                      String packagePath, String version) {
        extensionRepository.addOrUpdateExtension(extensionId, name, developer, packagePath, version);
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

    @Override
    public void addBookmarkFolder(String userId, String parentPath, String name)
            throws UserProfileNotFoundException, FolderNotFoundException {
        // Missing parent folders are created: folders.csv relies on it
        userAccountRepository.getUserOrThrow(userId).getBookmarkTree().createdFolder(parentPath, name);
    }

    @Override
    public Iterator<Bookmark> getBookmarksByFolder(String userId, String folderPath)
            throws UserProfileNotFoundException, FolderNotFoundException, BookmarkNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        if (!user.getBookmarkTree().exists(folderPath)) {
            throw new FolderNotFoundException();
        }
        return user.getBookmarkTree().getBookmarks(folderPath);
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
    @Override
    public Iterator<Rating> getRatingsByExtension(String extensionId)
            throws ExtensionNotFoundException, NoRatingsException {
        Extension extension = extensionRepository.getExtensionOrThrow(extensionId);
        if (extension.getNumRatings() == 0) {
            throw new NoRatingsException();
        }
        return extension.getRatings();
    }
    @Override
    public Iterator<Extension> getTop10MostRatedExtensions() throws NoRatingsException {
        if (topRatedExtensions.isEmpty()) {
            throw new NoRatingsException();
        }
        return topRatedExtensions.values();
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

    @Override
    public void addWebPage(String url, String title, String domain) throws DNSResolverException {
        if (dnsResolver.getDNSEntry(domain) == null) {
            throw new DNSResolverException();
        }
        WebPage page = webPageRepository.getWebPage(url);
        if (page == null) {
            page = new WebPage(url);
            webPageRepository.add(page);
        }
        page.update(title, domain);
    }

    /** Lets the helper (same package) read a profile without touching protected fields. */
    UserProfile findUser(String userId) {
        return userAccountRepository.getUserAccount(userId);
    }
}
