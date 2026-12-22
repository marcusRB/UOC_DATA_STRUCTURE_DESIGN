package uoc.ds.pr.pr2;

import edu.uoc.ds.traversal.Iterator;
import org.junit.jupiter.api.*;

import uoc.ds.pr.util.FactoryBrowser;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.util.CSVDataLoader;
import uoc.ds.pr.util.DateUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static uoc.ds.pr.util.BrowserHelperTest.assertIterable;

public class BrowserPR2Test {

    protected uoc.ds.pr.pr3.Browser browser;
    protected BrowserHelper helper;

    @BeforeEach
    public void setUp() throws Exception {
        this.browser = FactoryBrowser.getComputerProjects();
        this.helper = this.browser.getHelper();

        assertEquals(0, helper.numUserProfiles());
        CSVDataLoader.addUsers(browser);
        assertEquals(65, helper.numUserProfiles());

        CSVDataLoader.addFolders(browser);
        CSVDataLoader.addBookmarks(browser);
        CSVDataLoader.addDNSEntries(browser);

        assertEquals(16, helper.numDNSEntries());

    }


    @AfterEach
    public void tearDown() {
        this.browser = null;
    }


    @Test
    @DisplayName("addUserProfileTest: Add and update a UserProfile successfully")
    public void addUserProfileTest() throws DSException {

        assertEquals(65, helper.numUserProfiles());
        browser.addUserProfile("USER91", "user 91", "user91", "12345");
        assertEquals(65 + 1, helper.numUserProfiles());

        final UserProfile userProfile91 = helper.getUserProfile("USER91");
        assertNotNull(userProfile91, "The user USER91 should exist");

        assertAll("USER91 account properties",
                () -> assertEquals("user 91", userProfile91.getName(), "Name does not match"),
                () -> assertEquals("user91", userProfile91.getUser(), "Username does not match"),
                () -> assertEquals("12345", userProfile91.getPass(), "Password does not match"),
                () -> assertTrue(userProfile91.hasEmptyRootFolder()),
                () -> assertEquals("/", userProfile91.getRootFolder().getName())
        );

        browser.addUserProfile("USER91", "User 91 Updated", "user91_v2", "01cfcd4f6b8770febfb40cb906715822");

        assertEquals(66, helper.numUserProfiles());

        final UserProfile updateduserProfile91 = helper.getUserProfile("USER91");

        assertAll("USER91 updated properties",
                () -> assertEquals("User 91 Updated", updateduserProfile91.getName(), "Name does not match"),
                () -> assertEquals("user91_v2", updateduserProfile91.getUser(), "Username does not match"),
                () -> assertEquals("01cfcd4f6b8770febfb40cb906715822", updateduserProfile91.getPass(), "Password hash does not match"),
                () -> assertTrue(userProfile91.hasEmptyRootFolder()),
                () -> assertEquals("/", userProfile91.getRootFolder().getName())
        );
    }

    @Test
    @DisplayName("addBookmarkTest: Add and update a bookmark for an existing user account")
    public void addBookmarkTest() throws DSException {


        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.addBookmark("USER_UNKNOWN", "Unknown City", "https://www.unknowncity.com", "/Travel/Unknown");
        });

        assertThrows(FolderNotFoundException.class, () -> {
            browser.addBookmark("U1", "Granada Tourism", "https://www.turismogranada.org", "/Travel/Unknown");
        });

        int initialUser1Bookmarks = helper.numBookmarksByUser("U1");

        browser.addBookmark("U1", "Granada Trism", "https://www.turismogranada.org", "/Travel/Europe/Spain/Andalusia");

        assertEquals(initialUser1Bookmarks + 1, helper.numBookmarksByUser("U1"));

        Bookmark bookmarkNew = helper.getBookmark("U1", "https://www.turismogranada.org");
        assertNotNull(bookmarkNew, "The bookmark for Granada Tourism should exist");

        assertAll("New bookmark properties",
                () -> assertEquals("Granada Trism", bookmarkNew.getTitle(), "Title does not match"),
                () -> assertEquals("/Travel/Europe/Spain/Andalusia", bookmarkNew.getPath(), "Path does not match")
        );

        browser.addBookmark("U1", "Granada Tourism", "https://www.turismogranada.org", "/Travel/Europe/Spain/Andalusia");

        assertEquals(initialUser1Bookmarks + 1, helper.numBookmarksByUser("U1"));

        Bookmark bookmarkUpdated = helper.getBookmark("U1", "https://www.turismogranada.org");
        assertAll("Updated bookmark properties",
                () -> assertEquals("Granada Tourism", bookmarkUpdated.getTitle(), "Title does not match"),
                () -> assertEquals("/Travel/Europe/Spain/Andalusia", bookmarkUpdated.getPath(), "Path does not match")
        );

        browser.addBookmark("U1", "Sevilla Tourism", "https://www.turismosevilla.org", "/Travel/Europe/Spain/Andalusia");
        assertEquals(initialUser1Bookmarks + 2, helper.numBookmarksByUser("U1"));

    }

    @Test
    @DisplayName("editConfigurationOptionTest: Add and update configuration options for an existing user account")
    public void editConfigurationOptionTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.editConfigurationOption("CO1", "USER_UNKNOWN", "theme", "dark");
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        final int initialCount = helper.numConfigurationOptionsByUser("U1");
        assertEquals(0, initialCount);
        browser.editConfigurationOption("CO1", "U1", "theme", "light");
        assertEquals(initialCount + 1, helper.numConfigurationOptionsByUser("U1"));
        browser.editConfigurationOption("CO2", "U1", "fontSize", "14px");
        assertEquals(initialCount + 2, helper.numConfigurationOptionsByUser("U1"));
        browser.editConfigurationOption("CO3", "U1", "homePage", "https://www.uoc.edu");
        assertEquals(initialCount + 3, helper.numConfigurationOptionsByUser("U1"));
        browser.editConfigurationOption("CO4", "U1", "notifications", "enabled");
        assertEquals(initialCount + 4, helper.numConfigurationOptionsByUser("U1"));

        final ConfigurationOption optTheme = helper.getConfigurationOption("U1", "CO1");
        assertNotNull(optTheme, "CO1 configuration option should exist");
        assertAll("CO1 initial properties",
                () -> assertEquals("theme", optTheme.getProperty(), "Property does not match"),
                () -> assertEquals("light", optTheme.getValue(), "Value does not match")
        );

        final ConfigurationOption optFontSize = helper.getConfigurationOption("U1", "CO2");
        assertNotNull(optFontSize, "CO2 configuration option should exist");
        assertAll("CO2 initial properties",
                () -> assertEquals("fontSize", optFontSize.getProperty(), "Property does not match"),
                () -> assertEquals("14px", optFontSize.getValue(), "Value does not match")
        );

        final ConfigurationOption optHomePage = helper.getConfigurationOption("U1", "CO3");
        assertNotNull(optHomePage, "CO3 configuration option should exist");
        assertAll("CO3 initial properties",
                () -> assertEquals("homePage", optHomePage.getProperty(), "Property does not match"),
                () -> assertEquals("https://www.uoc.edu", optHomePage.getValue(), "Value does not match")
        );

        final ConfigurationOption optNotif = helper.getConfigurationOption("U1", "CO4");
        assertNotNull(optNotif, "CO4 configuration option should exist");
        assertAll("CO4 initial properties",
                () -> assertEquals("notifications", optNotif.getProperty(), "Property does not match"),
                () -> assertEquals("enabled", optNotif.getValue(), "Value does not match")
        );

        browser.editConfigurationOption("CO1", "U1", "theme", "dark");
        browser.editConfigurationOption("CO2", "U1", "fontSize", "18px");
        browser.editConfigurationOption("CO4", "U1", "notifications", "disabled");

        assertAll("Updated configuration option values",
                () -> assertEquals("dark", helper.getConfigurationOption("U1", "CO1").getValue(), "CO1 value should be updated"),
                () -> assertEquals("18px", helper.getConfigurationOption("U1", "CO2").getValue(), "CO2 value should be updated"),
                () -> assertEquals("https://www.uoc.edu", helper.getConfigurationOption("U1", "CO3").getValue(), "CO3 value should remain unchanged"),
                () -> assertEquals("disabled", helper.getConfigurationOption("U1", "CO4").getValue(), "CO4 value should be updated")
        );
        assertEquals(initialCount + 4, helper.numConfigurationOptionsByUser("U1"));
    }


    @Test
    @DisplayName("installExtensionTest: Install extension for a valid user account")
    public void installExtensionTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.installExtension("USER_UNKNOWN", "EXT1");
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        assertThrows(ExtensionNotFoundException.class, () -> {
            browser.installExtension("U1", "EXTENSION_UNKNOWN");
        }, "Should throw ExtensionNotFoundException when the user does not exist");

        CSVDataLoader.addCertifiedExtensions(browser);
        assertEquals(50, helper.numExtensions());

        assertEquals(0, helper.numExtensionsByUser("U1"));
        browser.installExtension("U1", "EXT1");
        assertEquals(1, helper.numExtensionsByUser("U1"));

        assertThrows(ExtensionAlreadyInstalledException.class, () -> {
            browser.installExtension("U1", "EXT1");
        }, "Should throw ExtensionAlreadyInstalledException when the extension is already installed for the user");


        final Extension ext = helper.getExtension("EXT1");


    }

    @Test
    @DisplayName("rateExtensionTest: Add comment to extension and handle exception cases")
    public void rateExtensionTest() throws DSException {
        CSVDataLoader.addCertifiedExtensions(browser);
        browser.installExtension("U1", "EXT1");


        final Extension extension = helper.getExtension("EXT1");
        assertNotNull(extension, "Extension EXT1 should exist");

        final UserProfile userProfileU1 = helper.getUserProfile("U1");
        assertNotNull(userProfileU1, "User U1 should exist");

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.rateExtension("USER_UNKNOWN", "EXT1", Browser.Score.FIVE,
                    "Great extension!", DateUtils.createDateTime("16-12-2027 10:00:00"));
        }, "Should throw ExtensionNotFoundException when the extension does not exist");

        assertThrows(ExtensionNotFoundException.class, () -> {
            browser.rateExtension("EXT1", "EXTENSION_UNKNOWN", Browser.Score.FIVE,
                    "Great extension!", DateUtils.createDateTime("16-12-2027 10:00:00"));
        }, "Should throw UserProfileNotFoundException when the user does not exist");


        final int initialCommentsCount = helper.numRatingsByExtension("EXT1");
        assertEquals(initialCommentsCount, helper.numRatingsByExtension("EXT1"),
                "Comments count for EXT1");

        browser.rateExtension("U1", "EXT1", Browser.Score.FIVE,
                "Great extension!", DateUtils.createDateTime("16-12-2027 10:00:00"));


        browser.rateExtension("U2", "EXT1", Browser.Score.FOUR,
                "Nice extension!", DateUtils.createDateTime("16-12-2027 10:30:00"));

        browser.rateExtension("U3", "EXT1", Browser.Score.FOUR,
                "Nice extension!", DateUtils.createDateTime("16-12-2027 10:50:00"));

        assertEquals(initialCommentsCount + 3, helper.numRatingsByExtension("EXT1"),
                "Comments count for EXT1 should increase by 1 after adding a comment");

        assertThrows(DuplicateRatingException.class, () -> {
            browser.rateExtension("U1", "EXT1", Browser.Score.FIVE,
                    "Great extension!", DateUtils.createDateTime("16-12-2027 10:00:00"));
        }, "Should throw DuplicateRatingException when the user has already rated the extension");


        browser.rateExtension("U3", "EXT2", Browser.Score.FOUR,
                "Nice extension!", DateUtils.createDateTime("16-12-2027 10:50:00"));

        browser.rateExtension("U4", "EXT2", Browser.Score.FOUR,
                "Nice extension!", DateUtils.createDateTime("16-12-2027 10:50:00"));

        browser.rateExtension("U3", "EXT3", Browser.Score.FOUR,
                "Nice extension!", DateUtils.createDateTime("16-12-2027 10:50:00"));

    }


    @Test
    @DisplayName("getRatingsByExtensionTest: Retrieve ratings iterator and handle not found or empty ratings")
    public void getRatingsByExtensionTest() throws DSException {

        assertThrows(ExtensionNotFoundException.class, () -> {
            browser.getRatingsByExtension("EXTENSION_UNKNOWN");
        }, "Should throw ExtensionNotFoundException when the extension does not exist");

        this.rateExtensionTest();

        assertThrows(NoRatingsException.class, () -> {
            browser.getRatingsByExtension("EXT4");
        }, "Should throw NoRatingsException when the extension has no ratings");

        Iterator<Rating> it = browser.getRatingsByExtension("EXT1");

        assertTrue(it.hasNext());
        Rating rating1 = it.next();

        assertAll("First rating details",
                () -> assertEquals("U1", rating1.getUserProfile().getUserId(), "User value should be updated"),
                () -> assertEquals("tonystark", rating1.getUserProfile().getUser(), "User value should be updated"),
                () -> assertEquals("Great extension!", rating1.getComment()),
                () -> assertEquals(Browser.Score.FIVE, rating1.getScore())
        );

        assertTrue(it.hasNext());
        Rating rating2 = it.next();

        assertAll("Second rating details",
                () -> assertEquals("U2", rating2.getUserProfile().getUserId(), "User value should be updated"),
                () -> assertEquals("steverogers", rating2.getUserProfile().getUser(), "User value should be updated"),
                () -> assertEquals("Nice extension!", rating2.getComment()),
                () -> assertEquals(Browser.Score.FOUR, rating2.getScore())
        );

        assertTrue(it.hasNext());
        Rating rating3 = it.next();

        assertAll("Third rating details",
                () -> assertEquals("U3", rating3.getUserProfile().getUserId(), "User value should be updated"),
                () -> assertEquals("natasharomanoff", rating3.getUserProfile().getUser(), "User value should be updated"),
                () -> assertEquals("Nice extension!", rating3.getComment()),
                () -> assertEquals(Browser.Score.FOUR, rating3.getScore())
        );

        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("getTop10MostRatedExtensionsTest: ...")

    public void getTop10MostRatedExtensionsTest() throws DSException {
        assertThrows(NoRatingsException.class, () -> {
            browser.getTop10MostRatedExtensions();
        }, "Should throw NoRatingsException if there are no ratings");

        rateExtensionTest();

        Iterator<Extension> it = browser.getTop10MostRatedExtensions();

        assertTrue(it.hasNext());
        Extension extension1 = it.next();
        assertAll("Extension 1",
                () -> assertEquals("EXT1", extension1.getExtensionId()),
                () -> assertEquals(3, extension1.getNumRatings())
        );

        assertTrue(it.hasNext());
        Extension extension2 = it.next();
        assertAll("Extension 2",
                () -> assertEquals("EXT2", extension2.getExtensionId()),
                () -> assertEquals(2, extension2.getNumRatings())
        );

        assertTrue(it.hasNext());
        Extension extension3 = it.next();
        assertAll("Extension 3",
                () -> assertEquals("EXT3", extension3.getExtensionId()),
                () -> assertEquals(1, extension3.getNumRatings())
        );


        assertFalse(it.hasNext());

    }

    @Test
    @DisplayName("visitWebTest: Record web visits for multiple users and handle non-existent user exceptions")
    public void visitWebTest() throws DSException {

        final int initialU1History = helper.numHistoryByUser("U1");
        final int initialU2History = helper.numHistoryByUser("U2");
        final int initialU5History = helper.numHistoryByUser("U5");
        final int initialU7History = helper.numHistoryByUser("U7");

        assertAll("Initial user history counts",
                () -> assertEquals(initialU1History, helper.numHistoryByUser("U1"), "U1 initial history count mismatch"),
                () -> assertEquals(initialU2History, helper.numHistoryByUser("U2"), "U2 initial history count mismatch"),
                () -> assertEquals(initialU5History, helper.numHistoryByUser("U5"), "U5 initial history count mismatch"),
                () -> assertEquals(initialU7History, helper.numHistoryByUser("U7"), "U7 initial history count mismatch")
        );

        CSVDataLoader.openTabs(browser);
        CSVDataLoader.addWebPages(browser);
        CSVDataLoader.addVisitsWeb(browser);

        assertAll("User history counts after CSV data load",
                () -> assertEquals(initialU1History + 16, helper.numHistoryByUser("U1"), "U1 history count should increase by 9"),
                () -> assertEquals(initialU2History + 6, helper.numHistoryByUser("U2"), "U2 history count should increase by 6"),
                () -> assertEquals(initialU5History + 5, helper.numHistoryByUser("U5"), "U5 history count should increase by 5"),
                () -> assertEquals(initialU7History + 5, helper.numHistoryByUser("U7"), "U7 history count should increase by 5")
        );


        LocalDateTime testDate = DateUtils.createDateTime("23-10-2026 11:35:00");

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.visitWeb("USER_UNKNOWN", "tab1", "https://www.uoc.edu", testDate);
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        browser.visitWeb("U1", "tab1", "https://www.uoc.edu", testDate);

        assertAll("U1 visits www.uoc.edu",
                () -> assertEquals(initialU1History + 17, helper.numHistoryByUser("U1"), "U1 history count should be initial + 10"),
                () -> assertEquals("https://www.uoc.edu", helper.getLastVisitedWeb("U1"), "Last visited web should be UOC")
        );

        final LocalDateTime date2 = DateUtils.createDateTime("23-10-2026 11:45:00");
        browser.visitWeb("U1", "tab1", "https://www.wikipedia.org", date2);

        WebPage webPage = helper.getCurrentWebPage("U1", "tab1");

        assertAll("U1 visits wikipedia.org",
                () -> assertEquals(initialU1History + 18, helper.numHistoryByUser("U1"), "U1 history count should be initial + 11"),
                () -> assertEquals("https://www.wikipedia.org", helper.getLastVisitedWeb("U1"), "Last visited web should be Wikipedia"),
                () -> assertEquals("https://www.wikipedia.org", helper.getCurrentWebPage("U1", "tab1").getUrl())
        );

        final LocalDateTime date3 = DateUtils.createDateTime("01-01-2026 00:45:00");
        browser.visitWeb("U1", "tab1", "https://www.wikipedia.org", date3);

        assertAll("U1 visits wikipedia.org",
                () -> assertEquals(initialU1History + 19, helper.numHistoryByUser("U1"), "U1 history count should be initial + 11"),
                () -> assertEquals("https://www.wikipedia.org", helper.getLastVisitedWeb("U1"), "Last visited web should be Wikipedia"),
                () -> assertEquals("https://www.wikipedia.org", helper.getCurrentWebPage("U1", "tab1").getUrl())
        );

        Iterator<HistoryWebPage> it = browser.getHistoryWebsByUser("U1");
        assertTrue(it.hasNext());
        HistoryWebPage historyWebPage = it.next();
        assertEquals(date3, historyWebPage.getDateTime());

        assertThrows(WebPageNotFoundException.class, () -> {
            browser.visitWeb("U1", "tab1", "https://UNKNOWN.COM", date2);
        }, "Should throw WebPageNotFoundException when the web page does not exist");

    }

    @Test
    @DisplayName("navigationBackAndForwardTest: Should correctly handle back and forward navigation using history stacks")
    public void navigationBackAndForwardTest() throws DSException {

        //  Visit pageA -> pageB -> pageC
        final String pageA = "https://www.uoc.edu";
        final String pageB = "https://www.github.com";
        final String pageC = "https://www.stackoverflow.com";

        CSVDataLoader.addUsers(browser);
        CSVDataLoader.addWebPages(browser);

        browser.openTab("U1", "tab1");

        browser.visitWeb("U1", "tab1", pageA, DateUtils.createDateTime("15-01-2026 10:00:00"));
        browser.visitWeb("U1", "tab1", pageB, DateUtils.createDateTime("15-01-2026 10:05:00"));
        browser.visitWeb("U1", "tab1", pageC, DateUtils.createDateTime("15-01-2026 10:10:00"));

        // Current page after visits: pageC (https://www.stackoverflow.com")
        assertEquals(pageC, helper.getCurrentWebPage("U1", "tab1").getUrl(), "Current page should be https://www.stackoverflow.com");

        // Backward navigation (C -> B -> A)
        final WebPage backToB = browser.backWeb("U1", "tab1");
        assertEquals(pageB, backToB.getUrl(), "Going back from pageC should land on pageB (https://www.github.com)");

        final WebPage backToA = browser.backWeb("U1", "tab1");
        assertEquals(pageA, backToA.getUrl(), "Going back from B should land on pageA (https://www.uoc.edu)");


        // forward navigation (pageA -> pageB -> pageC)
        final WebPage forwardToB = browser.forwardWeb("U1", "tab1");
        assertEquals(pageB, forwardToB.getUrl(), "Going forward from A should land on pageB (https://www.github.com)");

        final WebPage forwardToC = browser.forwardWeb("U1", "tab1");
        assertEquals(pageC, forwardToC.getUrl(), "Going forward from B should land on pageC (https://www.stackoverflow.com)");


        // Visiting a new webpage clears the forward stack
        // Go back (C -> B)
        browser.backWeb("U1", "tab1"); // pageB (https://www.github.com)
        final String pageD = "https://www.nytimes.com";
        browser.visitWeb("U1", "tab1", pageD, DateUtils.createDateTime("15-01-2026 10:20:00"));

        assertAll("State after visiting new page D from history point B",
                () -> assertEquals(pageD, helper.getCurrentWebPage("U1", "tab1").getUrl(), "Current page should be D")
        );


        browser.openTab("U1", "tab2");
        browser.visitWeb("U1", "tab2", pageD, DateUtils.createDateTime("15-12-2026 10:20:00"));
        assertAll("State after visiting new page D from history point B",
                () -> assertEquals(pageD, helper.getCurrentWebPage("U1", "tab2").getUrl(), "Current page should be D")
        );


    }


    @Test
    @DisplayName("getTop10MostVisitedWebs: Get Top 10 Most Visited Webs across all user profiles or throw exception if no visits exist")
    public void getTop10MostVisitedWebs() throws DSException {

        assertThrows(NoWebPagesFoundException.class, () -> {
            browser.getTop10MostVisitedWebs();
        }, "Should throw NoHistoryFoundException when no web visits exist in any user history");

        CSVDataLoader.addUsers(browser);
        CSVDataLoader.openTabs(browser);
        CSVDataLoader.addWebPages(browser);
        CSVDataLoader.addVisitsWeb(browser);

        Iterator<WebPage> itMostVisitedWeb = browser.getTop10MostVisitedWebs();

        assertTrue(itMostVisitedWeb.hasNext());
        WebPage mostVisitedWeb1 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb1, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.github.com/docs/api/v2", mostVisitedWeb1.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb1.getUrl(), "Web page title should not be null"),
                () -> assertEquals(10, mostVisitedWeb1.getVisits())
        );

        assertTrue(itMostVisitedWeb.hasNext());
        final WebPage mostVisitedWeb2 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb2, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.bbc.com/news/tech", mostVisitedWeb2.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb2.getUrl(), "Web page title should not be null"),
                () -> assertEquals(7, mostVisitedWeb2.getVisits())
        );

        assertTrue(itMostVisitedWeb.hasNext());
        final WebPage mostVisitedWeb3 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb3, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.bbc.com/courses/ds", mostVisitedWeb3.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb3.getUrl(), "Web page title should not be null"),
                () -> assertEquals(6, mostVisitedWeb3.getVisits())
        );

        assertTrue(itMostVisitedWeb.hasNext());
        final WebPage mostVisitedWeb4 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb4, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.bbc.com/settings/privacy", mostVisitedWeb4.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb4.getUrl(), "Web page title should not be null"),
                () -> assertEquals(6, mostVisitedWeb4.getVisits())
        );
        assertTrue(itMostVisitedWeb.hasNext());
        final WebPage mostVisitedWeb5 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb5, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.uoc.edu", mostVisitedWeb5.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb5.getUrl(), "Web page title should not be null"),
                () -> assertEquals(6, mostVisitedWeb5.getVisits())
        );

        assertTrue(itMostVisitedWeb.hasNext());
        final WebPage mostVisitedWeb6 = itMostVisitedWeb.next();

        assertNotNull(mostVisitedWeb6, "The returned most visited web page should not be null");

        assertAll("Global most visited web page properties",
                () -> assertEquals("https://www.amazon.com/forum/questions/1029", mostVisitedWeb6.getUrl(),
                        "URL should match the globally most visited page"),
                () -> assertNotNull(mostVisitedWeb6.getUrl(), "Web page title should not be null"),
                () -> assertEquals(5, mostVisitedWeb6.getVisits())
        );

        final String newUrl = "https://www.uoc.edu/dataStructuresAreCool";
        browser.addWebPage(newUrl, "Data Structures course", "www.uoc.edu");

        browser.visitWeb("U1", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 09:00:00"));
        browser.visitWeb("U2", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 10:00:00"));
        browser.visitWeb("U3", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 11:00:00"));
        browser.visitWeb("U4", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 12:00:00"));
        browser.visitWeb("U5", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 13:00:00"));
        browser.visitWeb("U6", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 14:00:00"));
        browser.visitWeb("U7", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 15:00:00"));
        browser.visitWeb("U8", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 16:00:00"));
        browser.visitWeb("U9", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 17:00:00"));
        browser.visitWeb("U10", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 18:00:00"));
        browser.visitWeb("U10", "tab1", newUrl, DateUtils.createDateTime("15-01-2026 19:00:00"));

        Iterator<WebPage> iterator = browser.getTop10MostVisitedWebs();

        assertTrue(iterator.hasNext());
        final WebPage mostVisitedWeb2_1 = iterator.next();

        assertAll("Global most visited web page properties after new visits",
                () -> assertEquals(newUrl, mostVisitedWeb2_1.getUrl(),
                        "URL should now match the newly introduced most visited page"),
                () -> assertNotNull(mostVisitedWeb2_1.getUrl(), "Web page URL should not be null"),
                () -> assertEquals(11, mostVisitedWeb2_1.getVisits(), "Updated visit count should equal 9")
        );

        assertTrue(iterator.hasNext());
        final WebPage mostVisitedWeb2_2 = iterator.next();

        assertAll("Global most visited web page properties after new visits",
                () -> assertEquals("https://www.github.com/docs/api/v2", mostVisitedWeb2_2.getUrl(),
                        "URL should now match the newly introduced most visited page"),
                () -> assertNotNull(mostVisitedWeb2_2.getUrl(), "Web page URL should not be null"),
                () -> assertEquals(10, mostVisitedWeb2_2.getVisits(), "Updated visit count should equal 9")
        );

        assertTrue(iterator.hasNext());
        final WebPage mostVisitedWeb2_3 = iterator.next();

        assertAll("Global most visited web page properties after new visits",
                () -> assertEquals("https://www.bbc.com/news/tech", mostVisitedWeb2_3.getUrl(),
                        "URL should now match the newly introduced most visited page"),
                () -> assertNotNull(mostVisitedWeb2_3.getUrl(), "Web page URL should not be null"),
                () -> assertEquals(7, mostVisitedWeb2_3.getVisits(), "Updated visit count should equal 9")
        );
    }

    @Test
    @DisplayName("getMostVisitedWebByUserTest: Get most visited web page by user or throw exception if user or history does not exist")
    public void getMostVisitedWebByUserTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getMostVisitedWebByUser("USER_UNKNOWN");
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        browser.addUserProfile("USER_NO_HISTORY", "No History User", "nohistory", "12345");

        assertThrows(NoWebPagesFoundException.class, () -> {
            browser.getMostVisitedWebByUser("USER_NO_HISTORY");
        }, "Should throw NoHistoryFoundException when the user has no history or visited web pages");

        CSVDataLoader.openTabs(browser);
        CSVDataLoader.addWebPages(browser);
        CSVDataLoader.addVisitsWeb(browser);

        final WebPage mostVisitedWeb = browser.getMostVisitedWebByUser("U1");

        assertNotNull(mostVisitedWeb, "The returned most visited web page should not be null");

        assertAll("Most visited web page properties for U1",
                () -> assertEquals("https://www.github.com/docs/api/v2", mostVisitedWeb.getUrl(), "URL does not match the most visited page"),
                () -> assertNotNull(mostVisitedWeb.getUrl(), "Web page title should not be null")
        );
    }


    @Test
    @DisplayName("getHistoryWebsByUserTest: Get history webs by user or throw exception if user or history does not exist")
    public void getHistoryWebsByUserTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getHistoryWebsByUser("USER_UNKNOWN");
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        browser.addUserProfile("USER_NO_HISTORY", "No History User", "nohistory", "12345");

        assertThrows(NoHistoryFoundException.class, () -> {
            browser.getHistoryWebsByUser("USER_NO_HISTORY");
        }, "Should throw NoHistoryFoundException when the user has no history");

        CSVDataLoader.openTabs(browser);
        CSVDataLoader.addWebPages(browser);
        CSVDataLoader.addVisitsWeb(browser);

        final Iterator<HistoryWebPage> historyIterator = browser.getHistoryWebsByUser("U1");
        assertNotNull(historyIterator, "The returned iterator should not be null");
        assertIterable(
                historyIterator,
                web -> web.getUrl() + " | " + web.getDateTime(),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("01-01-2026 10:15:00"),
                "https://www.github.com/settings/privacy | " + DateUtils.createDateTime("01-01-2026 11:27:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("04-01-2026 11:30:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("05-01-2026 14:20:00"),
                "https://www.nytimes.com/explore/popular | " + DateUtils.createDateTime("06-01-2026 00:56:00"),
                "https://www.nytimes.com/docs/api/v2 | " + DateUtils.createDateTime("06-01-2026 13:53:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("06-01-2026 18:10:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("07-01-2026 10:15:00"),
                "https://www.amazon.com/dashboard | " + DateUtils.createDateTime("08-01-2026 00:07:00"),
                "https://www.wikipedia.org/news/tech | " + DateUtils.createDateTime("08-01-2026 20:11:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("09-01-2026 14:15:00"),
                "https://www.uoc.edu | " + DateUtils.createDateTime("09-01-2026 21:04:00"),
                "https://www.bbc.com/user/profile | " + DateUtils.createDateTime("09-01-2026 23:36:00"),
                "https://www.linkedin.com/settings/privacy | " + DateUtils.createDateTime("12-01-2026 03:12:00"),
                "https://www.reddit.com/forum/questions/1029 | " + DateUtils.createDateTime("12-01-2026 22:24:00"),
                "https://www.github.com/docs/api/v2 | " + DateUtils.createDateTime("13-01-2026 06:15:00")
        );
    }


    @Test
    @DisplayName("getAllBookmarksByUserTest: Get all bookmarks by user or throw exception if user or bookmarks do not exist")
    public void getAllBookmarksByUserTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getAllBookmarksByUser("USER_UNKNOWN");
        }, "Should throw userProfileNotFoundException when the user does not exist");

        browser.addUserProfile("USER_NO_BOOKMARKS", "No Bookmarks User", "nobookmarks", "12345");

        assertThrows(NoBookmarksFoundException.class, () -> {
            browser.getAllBookmarksByUser("USER_NO_BOOKMARKS");
        }, "Should throw NoBookmarksFoundException when the user has no bookmarks");

        assertEquals(6, helper.numBookmarksByUser("U1"));

        final Iterator<Bookmark> bookmarksIterator = browser.getAllBookmarksByUser("U1");
        assertIterable(
                bookmarksIterator,
                b -> b.getTitle() + " | " + b.getUrl() + " | " + b.getPath(),
                "Paris Guide | https://www.paris.fr | /Travel/Europe",
                "Visit London | https://www.london.gov.uk | /Travel/Europe",
                "Rome Tourism | https://www.turismoroma.it | /Travel/Europe/Italy",
                "Berlin Official | https://www.berlin.de | /Travel/Europe/Germany",
                "Madrid Destino | https://www.esmadrid.com | /Travel/Europe/Spain",
                "Barcelona Turisme | https://www.barcelonaturisme.com | /Travel/Europe/Spain"
        );
    }

    @Test
    @DisplayName("getTotalUsersAccountsTest: Get the total count of registered user accounts before and after modifications")
    public void getTotalUsersAccountsTest() throws DSException {

        final int initialUsersCount = browser.getTotalUsersAccounts();

        assertEquals(65, initialUsersCount);

        browser.addUserProfile("USER_TEST_TOTAL", "Test User Total", "usertesttotal", "password123");

        final int countAfterAdd = browser.getTotalUsersAccounts();

        assertAll("Total users count after adding a new user account",
                () -> assertEquals(initialUsersCount + 1, countAfterAdd,
                        "Total users count should increase by 1 after adding an account"),
                () -> assertNotNull(helper.getUserProfile("USER_TEST_TOTAL"),
                        "The newly created user account should exist")
        );
    }
}