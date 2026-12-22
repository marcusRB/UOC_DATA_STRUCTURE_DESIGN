package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;

import java.time.LocalDateTime;

/**
 * Defines the additional operations supported by the PR3 browser simulator.
 *
 * <p>The browser manages web-page navigation graphs, bookmark folders, tabs,
 * downloads and extension ratings.</p>
 */
public interface Browser extends uoc.ds.pr.pr2.Browser {

    /** Priority assigned to a download request. */
    public enum Urgency {
        /** Highest download priority. */
        HIGH,
        /** Standard download priority. */
        NORMAL,
        /** Lowest download priority. */
        LOW
    }

    /**
     * Adds a web page or updates an existing page with the supplied title and domain.
     *
     * @param url URL that uniquely identifies the web page
     * @param title title of the web page
     * @param domain DNS domain that hosts the web page
     * @throws DNSResolverException if the domain has no DNS entry
     */
    void addWebPage(String url, String title, String domain) throws DNSResolverException;

    /**
     * Adds a certified extension or updates an existing extension with the supplied data.
     *
     * @param extensionId unique identifier of the extension
     * @param name display name of the extension
     * @param developer name of the extension developer
     * @param packagePath package or installation path of the extension
     * @param version extension version
     */
    void addCertifiedExtension(String extensionId, String name, String developer, String packagePath, String version);

    /**
     * Adds a bookmark folder below an existing parent folder.
     *
     * @param userId unique identifier of the profile
     * @param parentPath path of the existing parent folder
     * @param name name of the new folder
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws FolderNotFoundException if the parent folder does not exist
     */
    void addBookmarkFolder(String userId, String parentPath, String name) throws UserProfileNotFoundException, FolderNotFoundException;

    /**
     * Returns the bookmarks stored directly in a folder.
     *
     * @param userId unique identifier of the profile
     * @param folderPath path of the bookmark folder
     * @return an iterator over the bookmarks in the folder
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws FolderNotFoundException if the folder does not exist
     * @throws BookmarkNotFoundException if the folder contains no bookmarks
     */
    Iterator<Bookmark> getBookmarksByFolder(String userId, String folderPath) throws UserProfileNotFoundException, FolderNotFoundException, BookmarkNotFoundException;

    /**
     * Opens a new tab for a user's profile.
     *
     * @param userId unique identifier of the profile
     * @param tabId unique identifier of the tab
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws TabAlreadyExistsException if a tab with the same identifier is already open
     */
    void openTab(String userId, String tabId) throws UserProfileNotFoundException, TabAlreadyExistsException;

    /**
     * Closes an open tab belonging to a user's profile.
     *
     * @param userId unique identifier of the profile
     * @param tabId unique identifier of the tab
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws TabNotFoundException if the tab does not exist
     */
    void closeTab(String userId, String tabId) throws UserProfileNotFoundException, TabNotFoundException;

    /**
     * Counts a user's recorded visits to a web page.
     *
     * @param userId unique identifier of the profile
     * @param url URL of the web page
     * @return number of visits by the user to the page
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws WebPageNotFoundException if the web page does not exist
     */
    int getVisitsByUserAndPage(String userId, String url) throws UserProfileNotFoundException, WebPageNotFoundException;

    /**
     * Requests a download and adds it to a user's pending-download queue.
     *
     * @param downloadId unique identifier of the download
     * @param userId unique identifier of the profile
     * @param url URL from which the file is downloaded
     * @param fileName name of the downloaded file
     * @param size size of the download
     * @param urgency download urgency
     * @param dateTime date and time of the download request
     * @throws UserProfileNotFoundException if the profile does not exist
     */
    void requestDownload(String downloadId, String userId, String url, String fileName, int size,
                         Urgency urgency, LocalDateTime dateTime) throws UserProfileNotFoundException;

    /**
     * Processes the user's next pending download and moves it to the completed list.
     *
     * @param userId unique identifier of the profile
     * @return the processed download
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws NoPendingDownloadsException if the user has no pending downloads
     */
    Download processDownload(String userId) throws UserProfileNotFoundException, NoPendingDownloadsException;

    /**
     * Returns the user's completed downloads.
     *
     * @param userId unique identifier of the profile
     * @return an iterator over the user's completed downloads
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws NoCompletedDownloadsException if the user has no completed downloads
     */
    Iterator<Download> getCompletedDownloads(String userId) throws UserProfileNotFoundException, NoCompletedDownloadsException;

    /**
     * Returns all ratings recorded for an extension.
     *
     * @param extensionId unique identifier of the extension
     * @return an iterator over the extension's ratings
     * @throws ExtensionNotFoundException if the extension does not exist
     * @throws NoRatingsException if the extension has no ratings
     */
    Iterator<Rating> getRatingsByExtension(String extensionId) throws ExtensionNotFoundException, NoRatingsException;

    /**
     * Returns up to ten extensions with the greatest number of ratings.
     *
     * @return an iterator over the extensions having the most ratings
     * @throws NoRatingsException if no extension has received a rating
     */
    Iterator<Extension> getTop10MostRatedExtensions() throws NoRatingsException;

    /**
     * Returns a helper for read-only inspection of browser data and DNS registration.
     *
     * @return a helper associated with this browser
     */
    BrowserHelper getHelper();


    /**
     * Returns the pages that can be reached directly from the supplied page.
     *
     * @param url URL of the source web page
     * @return an iterator over the directly reachable next pages
     * @throws WebPageNotFoundException if the source web page does not exist
     * @throws NoNextPagesException if the source page has no outgoing transitions
     */
    Iterator<WebPage> getNextPages(String url)
            throws WebPageNotFoundException, NoNextPagesException;

    /**
     * Returns the directly reachable page with the greatest transition count
     * from the supplied page.
     *
     * @param url URL of the source web page
     * @return the next page selected most frequently
     * @throws WebPageNotFoundException if the source web page does not exist
     * @throws NoNextPagesException if the source page has no outgoing transitions
     */
    WebPage getMostFrequentNextPage(String url) throws WebPageNotFoundException, NoNextPagesException;

    /**
     * Returns pages reached by a two-transition navigation from the supplied page,
     * excluding the source page and pages that are direct neighbours.
     *
     * @param url URL of the source web page
     * @return an iterator over the suggested pages
     * @throws WebPageNotFoundException if the source web page does not exist
     * @throws NoSuggestedPagesException if there are no suggested pages
     */
    Iterator<WebPage> getSuggestedPages(String url)
            throws WebPageNotFoundException, NoSuggestedPagesException;

    /**
     * Returns pages that have a direct outgoing transition to the supplied page.
     *
     * @param url URL of the destination web page
     * @return an iterator over the directly preceding pages
     * @throws WebPageNotFoundException if the destination web page does not exist
     * @throws NoPreviousPagesException if the destination page has no incoming transitions
     */
    Iterator<WebPage> getPreviousPages(String url)
            throws WebPageNotFoundException, NoPreviousPagesException;

}
