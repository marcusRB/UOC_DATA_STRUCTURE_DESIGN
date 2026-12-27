// src/main/java/uoc/ds/pr/pr3/BrowserImpl.java
package uoc.ds.pr.pr3;

import edu.uoc.ds.adt.nonlinear.graphs.DirectedEdge;
import edu.uoc.ds.adt.nonlinear.graphs.DirectedGraph;
import edu.uoc.ds.adt.nonlinear.graphs.DirectedGraphImpl;
import edu.uoc.ds.adt.nonlinear.graphs.Edge;
import edu.uoc.ds.adt.nonlinear.graphs.Vertex;
import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.List;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.pr2.BrowserPR2Impl;
import java.time.LocalDateTime;

public class BrowserImpl extends BrowserPR2Impl implements Browser {

    /** Vertices are URLs; each edge label counts the times that transition happened. */
    private final DirectedGraph<String, Integer> transitions = new DirectedGraphImpl<>();

    @Override
    protected void registerTransition(WebPage from, WebPage to) {
        Vertex<String> source = vertexFor(from.getUrl());
        Vertex<String> target = vertexFor(to.getUrl());
        DirectedEdge<Integer, String> edge = transitions.getEdge(source, target);
        if (edge == null) {
            edge = transitions.newEdge(source, target);
            edge.setLabel(1);
        } else {
            edge.setLabel(edge.getLabel() + 1);
        }
    }

    private Vertex<String> vertexFor(String url) {
        Vertex<String> vertex = transitions.getVertex(url);
        return (vertex != null) ? vertex : transitions.newVertex(url);
    }

    private WebPage getWebPageOrThrow(String url) throws WebPageNotFoundException {
        WebPage page = webPageRepository.getWebPage(url);
        if (page == null) {
            throw new WebPageNotFoundException();
        }
        return page;
    }

    /** Pages one transition after (outgoing) or before the given one. */
    private List<WebPage> neighbours(String url, boolean outgoing) {
        List<WebPage> result = new LinkedList<>();
        Vertex<String> vertex = transitions.getVertex(url);
        if (vertex == null) return result;
        Iterator<Edge<Integer, String>> it = outgoing
                ? transitions.edgesWithSource(vertex)
                : transitions.edgedWithDestination(vertex);
        while (it.hasNext()) {
            DirectedEdge<Integer, String> edge = (DirectedEdge<Integer, String>) it.next();
            Vertex<String> other = outgoing ? edge.getVertexDst() : edge.getVertexSrc();
            result.insertEnd(webPageRepository.getWebPage(other.getValue()));
        }
        return result;
    }

    private boolean contains(List<WebPage> pages, WebPage page) {
        Iterator<WebPage> it = pages.values();
        while (it.hasNext()) {
            if (it.next() == page) return true;
        }
        return false;
    }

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

    @Override
    public int getVisitsByUserAndPage(String userId, String url)
            throws UserProfileNotFoundException, WebPageNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        getWebPageOrThrow(url);
        return user.getVisits(url);
    }
    @Override
    public void requestDownload(String downloadId, String userId, String url, String fileName, int size,
                                Urgency urgency, LocalDateTime dateTime) throws UserProfileNotFoundException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        user.addDownload(new Download(downloadId, url, fileName, size, urgency, dateTime));
    }
    @Override
    public Download processDownload(String userId)
            throws UserProfileNotFoundException, NoPendingDownloadsException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        if (user.numPendingDownloads() == 0) {
            throw new NoPendingDownloadsException();
        }
        return user.processNextDownload();
    }
    @Override
    public Iterator<Download> getCompletedDownloads(String userId)
            throws UserProfileNotFoundException, NoCompletedDownloadsException {
        UserProfile user = userAccountRepository.getUserOrThrow(userId);
        if (user.numCompletedDownloads() == 0) {
            throw new NoCompletedDownloadsException();
        }
        return user.completedDownloads();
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
    @Override
    public Iterator<WebPage> getNextPages(String url) throws WebPageNotFoundException, NoNextPagesException {
        getWebPageOrThrow(url);
        List<WebPage> result = neighbours(url, true);
        if (result.isEmpty()) {
            throw new NoNextPagesException();
        }
        return result.values();
    }
    @Override
    public WebPage getMostFrequentNextPage(String url) throws WebPageNotFoundException, NoNextPagesException {
        getWebPageOrThrow(url);
        String best = null;
        int bestCount = 0;
        Vertex<String> vertex = transitions.getVertex(url);
        if (vertex != null) {
            Iterator<Edge<Integer, String>> it = transitions.edgesWithSource(vertex);
            while (it.hasNext()) {
                DirectedEdge<Integer, String> edge = (DirectedEdge<Integer, String>) it.next();
                String target = edge.getVertexDst().getValue();
                int count = edge.getLabel();
                if (count > bestCount || (count == bestCount && target.compareTo(best) < 0)) {
                    best = target;
                    bestCount = count;
                }
            }
        }
        if (best == null) {
            throw new NoNextPagesException();
        }
        return webPageRepository.getWebPage(best);
    }
    @Override
    public Iterator<WebPage> getSuggestedPages(String url)
            throws WebPageNotFoundException, NoSuggestedPagesException {
        WebPage source = getWebPageOrThrow(url);
        List<WebPage> direct = neighbours(url, true);
        List<WebPage> result = new LinkedList<>();
        Iterator<WebPage> first = direct.values();
        while (first.hasNext()) {
            Iterator<WebPage> second = neighbours(first.next().getUrl(), true).values();
            while (second.hasNext()) {
                WebPage page = second.next();
                if (page != source && !contains(direct, page) && !contains(result, page)) {
                    result.insertEnd(page);
                }
            }
        }
        if (result.isEmpty()) {
            throw new NoSuggestedPagesException();
        }
        return result.values();
    }
    @Override
    public Iterator<WebPage> getPreviousPages(String url)
            throws WebPageNotFoundException, NoPreviousPagesException {
        getWebPageOrThrow(url);
        List<WebPage> result = neighbours(url, false);
        if (result.isEmpty()) {
            throw new NoPreviousPagesException();
        }
        return result.values();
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
