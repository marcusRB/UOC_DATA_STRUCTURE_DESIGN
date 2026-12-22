package uoc.ds.pr.pr2;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.Bookmark;
import uoc.ds.pr.model.HistoryWebPage;
import uoc.ds.pr.model.WebPage;

import java.time.LocalDateTime;

/**
 * Defines the operations supported by the browser simulator.
 *
 * <p>The browser manages user profiles, bookmarks, configuration options,
 * extensions, browsing history and per-user navigation.</p>
 */
public interface Browser {

    public static final int MAX_TOP_VISITED_WEBS = 10;
    public static final int MAX_TOP_RATED_EXTENSIONS = 10;


    public enum Score {
        ONE(1),
        TWO(2),
        THREE(3),
        FOUR(4),
        FIVE(5);

        private final int value;

        Score(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /** Maximum number of configuration options supported per user profile. */
    public static final int MAX_CONFIGURATIONS = 200;


    /**
     * Adds a user profile, or updates the details of an existing profile.
     *
     * @param userId unique identifier of the profile
     * @param name user's display name
     * @param user username or account login name
     * @param pass password or password representation stored for the account
     */
    void addUserProfile(String userId, String name, String user, String pass);

    /**
     * Adds a bookmark to a user's profile, or updates the title and folder of
     * the bookmark if that URL is already saved.
     *
     * @param userId unique identifier of the profile
     * @param title bookmark title
     * @param url URL to bookmark; also identifies an existing bookmark
     * @param path folder path where the bookmark is saved
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws FolderNotFoundException if the folder does not exist
     */
    void addBookmark(String userId, String title, String url, String path) throws UserProfileNotFoundException, FolderNotFoundException;

    /**
     * Adds or updates a configuration option for a user's profile.
     *
     * @param coId unique identifier of the configuration option
     * @param userId unique identifier of the profile
     * @param property name of the configuration property
     * @param value value to assign to the property
     * @throws UserProfileNotFoundException if the profile does not exist
     */
    void editConfigurationOption(String coId, String userId, String property, String value) throws UserProfileNotFoundException;



    /**
     * Installs an extension in a user's profile.
     *
     * @param userId unique identifier of the profile
     * @param extensionId unique identifier of the extension
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws ExtensionNotFoundException if the extension does not exist
     * @throws ExtensionAlreadyInstalledException if the extension is already installed
     */
    void installExtension(String userId, String extensionId) throws UserProfileNotFoundException,
            ExtensionNotFoundException, ExtensionAlreadyInstalledException;


    /**
     * Adds a user's rating to an extension.
     *
     * @param userId unique identifier of the profile
     * @param extensionId unique identifier of the extension
     * @param score score assigned to the extension
     * @param comment optional comment accompanying the rating
     * @param date date and time of the rating
     * @throws ExtensionNotFoundException if the extension does not exist
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws DuplicateRatingException if the user has already rated the extension
     */
    void rateExtension(String userId, String extensionId, Score score, String comment, LocalDateTime date)
            throws ExtensionNotFoundException, UserProfileNotFoundException, DuplicateRatingException;

    /**
     * Visits a web page and records the visit in the user's history and
     * navigation history.
     *
     * @param userId unique identifier of the profile
     * @param tabId unique identifier of the tab used for navigation
     * @param url URL of the page to visit
     * @param dateTime date and time of the visit
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws WebPageNotFoundException if the page does not exist
     * @throws TabNotFoundException if the tab does not exist
     */
    void visitWeb(String userId, String tabId, String url, LocalDateTime dateTime) throws UserProfileNotFoundException, WebPageNotFoundException, TabNotFoundException;

    /**
     * Moves the user's navigation history back by one page.
     *
     * @param userId unique identifier of the profile
     * @param tabId unique identifier of the tab used for navigation
     * @return the previous page, or {@code null} if there is no page to go back to
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws TabNotFoundException if the tab does not exist
     */
    WebPage backWeb(String userId, String tabId) throws UserProfileNotFoundException, TabNotFoundException;

    /**
     * Moves the user's navigation history forward by one page.
     *
     * @param userId unique identifier of the profile
     * @param tabId unique identifier of the tab used for navigation
     * @return the next page, or {@code null} if there is no page to go forward to
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws TabNotFoundException if the tab does not exist
     */
    WebPage forwardWeb(String userId, String tabId) throws UserProfileNotFoundException, TabNotFoundException;

    /**
     * Returns up to ten pages with the greatest visit count across all profiles.
     *
     * @return an iterator over the most visited pages
     * @throws NoWebPagesFoundException if no page has been visited
     */
    Iterator<WebPage> getTop10MostVisitedWebs() throws NoWebPagesFoundException;

    /**
     * Returns the page with the greatest visit count for a user's profile.
     *
     * @param userId unique identifier of the profile
     * @return the user's most visited page
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws NoWebPagesFoundException if the user has not visited any page
     */
    WebPage getMostVisitedWebByUser(String userId) throws UserProfileNotFoundException, NoWebPagesFoundException;

    /**
     * Returns an iterator over the user's browsing history, in visit order.
     *
     * @param userId unique identifier of the profile
     * @return an iterator over the user's {@link HistoryWebPage} records
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws NoHistoryFoundException if the user has no recorded visits
     */
    Iterator<HistoryWebPage> getHistoryWebsByUser(String userId) throws UserProfileNotFoundException, NoHistoryFoundException;

    /**
     * Returns an iterator over all bookmarks saved by a user.
     *
     * @param userId unique identifier of the profile
     * @return an iterator over the user's bookmarks
     * @throws UserProfileNotFoundException if the profile does not exist
     * @throws NoBookmarksFoundException if the user has no saved bookmarks
     */
    Iterator<Bookmark> getAllBookmarksByUser(String userId) throws UserProfileNotFoundException, NoBookmarksFoundException;

    /**
     * Returns the number of registered user profiles.
     *
     * @return total number of user profiles
     */
    int getTotalUsersAccounts();

    /**
     * Returns a helper for read-only inspection of browser data and for
     * registering DNS entries.
     *
     * @return a helper associated with this browser
     */
    BrowserHelper getHelper();
}