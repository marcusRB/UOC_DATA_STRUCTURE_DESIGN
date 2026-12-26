// src/main/java/uoc/ds/pr/pr3/BrowserImpl.java
package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.*;
import uoc.ds.pr.pr2.BrowserPR2Impl;
import java.time.LocalDateTime;

public class BrowserImpl extends BrowserPR2Impl implements Browser {

    @Override public void addCertifiedExtension(String id, String name, String dev,
                                                String pkg, String ver) {
        throw new UnsupportedOperationException();
    }
    @Override public void openTab(String userId, String tabId) {
        throw new UnsupportedOperationException();
    }
    @Override public void closeTab(String userId, String tabId) {
        throw new UnsupportedOperationException();
    }
    @Override public void addBookmarkFolder(String userId, String parentPath, String name) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<Bookmark> getBookmarksByFolder(String userId, String folderPath) {
        throw new UnsupportedOperationException();
    }
    @Override public Integer getVisitsByUserAndPage(String userId, String url) {
        throw new UnsupportedOperationException();
    }
    @Override public void requestDownload(int id, String userId, String url,
                                          String name, int size, Urgency urgency,
                                          LocalDateTime dt) {
        throw new UnsupportedOperationException();
    }
    @Override public Download processDownload(String userId) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<Download> getCompletedDownloads(String userId) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<Rating> getRatingsByExtension(String extensionId) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<Extension> getTop10MostRatedExtensions() {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<WebPage> getNextPages(String url) {
        throw new UnsupportedOperationException();
    }
    @Override public WebPage getMostFrequentNextPage(String url) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<WebPage> getSuggestedPages(String url) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<WebPage> getPreviousPages(String url) {
        throw new UnsupportedOperationException();
    }
    @Override public BrowserHelper getHelper() {
        throw new UnsupportedOperationException();
    }

    public Folder resolveFolderForHelper(UserProfile u, String path) {
        return resolveFolder(u, path);
    }

}
