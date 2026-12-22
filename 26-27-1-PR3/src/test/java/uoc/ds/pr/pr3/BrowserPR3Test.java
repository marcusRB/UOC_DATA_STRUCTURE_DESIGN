package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.*;
import uoc.ds.pr.util.CSVDataLoader;
import uoc.ds.pr.util.DateUtils;
import uoc.ds.pr.util.FactoryBrowser;

import static org.junit.jupiter.api.Assertions.*;
import static uoc.ds.pr.util.BrowserHelperTest.assertIterable;

public class BrowserPR3Test {

    protected Browser browser;
    protected BrowserHelper helper;

    @BeforeEach
    public void setUp() throws Exception {
        browser = FactoryBrowser.getComputerProjects();
        helper = browser.getHelper();
    }


    @AfterEach
    public void tearDown() {
        this.browser = null;
    }


    @Test
    @DisplayName("addWebPageTest: Add and update a webPage successfully")
    public void addWebPageTest() throws DSException {

        CSVDataLoader.addDNSEntries(browser);
        assertThrows(DNSResolverException.class, () -> {
            browser.addWebPage("http://xxx.xxx.xx", "the title", "www.www.ww");
        }, "Should throw DNSResolverException when the domain does not exists");


        browser.addWebPage("http://www.google.com", "Google", "www.google.com");
        assertEquals(1, helper.numWebPages());

        browser.addWebPage("http://www.uoc.edu", "Universitat Orta de Catalunya", "www.uoc.edu");
        assertEquals(2, helper.numWebPages());

        WebPage webPage = helper.getWebPage("http://www.uoc.edu");
        assertAll("Webpage properties",
                () -> assertEquals("www.uoc.edu", webPage.getDomain()),
                () -> assertEquals("Universitat Orta de Catalunya", webPage.getTitle())
        );

        browser.addWebPage("http://www.uoc.edu", "Universitat Oberta de Catalunya", "www.uoc.edu");
        final WebPage webPageUpdated = helper.getWebPage("http://www.uoc.edu");

        assertAll("Webpage properties",
                () -> assertEquals("www.uoc.edu", webPageUpdated.getDomain()),
                () -> assertEquals("Universitat Oberta de Catalunya", webPageUpdated.getTitle())
        );

    }


    @Test
    @DisplayName("addCertifiedExtensionsTest: Add and update a Certified extensions successfully")
    public void addCertifiedExtensionsTest() throws DSException {

        assertEquals(0, helper.numExtensions());
        browser.addCertifiedExtension("aapbdbdomjkkjkaonfhkkikfgjllclebXX", "Google TranslateXXX", "GoogleYYY", "/packages/google-translate.crx", "2.0.15");
        assertEquals(1, helper.numExtensions());


        Extension extension = helper.getExtension("aapbdbdomjkkjkaonfhkkikfgjllclebXX");

        assertAll("Extension properties",
                () -> assertEquals("aapbdbdomjkkjkaonfhkkikfgjllclebXX", extension.getExtensionId(), "extensionId does not match"),
                () -> assertEquals("Google TranslateXXX", extension.getName(), "name does not match"),
                () -> assertEquals("GoogleYYY", extension.getDeveloper(), "Developer does not match"),
                () -> assertEquals("2.0.15", extension.getVersion(), "Version does not match")
        );


        browser.addCertifiedExtension("aapbdbdomjkkjkaonfhkkikfgjllclebXX", "Google Translate", "Google", "/packages/google-translate.crx", "2.0.15");
        assertEquals(1, helper.numExtensions());

        assertAll("Extension properties",
                () -> assertEquals("aapbdbdomjkkjkaonfhkkikfgjllclebXX", extension.getExtensionId(), "extensionId does not match"),
                () -> assertEquals("Google Translate", extension.getName(), "name does not match"),
                () -> assertEquals("Google", extension.getDeveloper(), "Developer does not match"),
                () -> assertEquals("2.0.15", extension.getVersion(), "Version does not match")
        );


        CSVDataLoader.addCertifiedExtensions(browser);
        assertEquals(51, helper.numExtensions());

    }


    @Test
    @DisplayName("openTabTest: Open a new tab and handle duplicate or unknown user errors")
    public void openTabTest() throws DSException {

        browser.addUserProfile("U1", "The User", "theUser", "12345678");

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.openTab("USER_UNKNOWN", "tab1");
        }, "Should throw UserProfileNotFoundException when the user does not exist");

        browser.openTab("U1", "tab1");
        assertEquals(1, helper.numTabs("U1"));

        assertThrows(TabAlreadyExistsException.class, () -> {
            browser.openTab("U1", "tab1");
        }, "Should throw TabAlreadyExistsException when the tab already exists");

        browser.openTab("U1", "tab2");
        assertEquals(2, helper.numTabs("U1"));

    }


    @Test
    @DisplayName("closeTabTest: Close open tabs and handle user or tab not found exceptions")
    public void closeTabTest() throws DSException {

        assertEquals(0, helper.numTabs("U1"));

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.closeTab("USER_UNKNOWN", "tab1");
        }, "Should throw UserProfileNotFoundException when the user does not exists");

        openTabTest();

        assertThrows(TabNotFoundException.class, () -> {
            browser.closeTab("U1", "TAB_UNKNOWN");
        }, "Should throw TabNotFoundException when the tab does not exists");

        assertEquals(2, helper.numTabs("U1"));

        String[] expectedTabs = new String[]{"tab1", "tab2"};
        assertIterable(helper.tabs("U1"), Tab::getId, "tab1", "tab2");

        browser.closeTab("U1", "tab1");
        assertEquals(1, helper.numTabs("U1"));

        assertIterable(helper.tabs("U1"), Tab::getId, "tab2");

        browser.closeTab("U1", "tab2");
        assertEquals(0, helper.numTabs("U1"));

    }

    @Test
    @DisplayName("addBookmarkFolderTest: Add and update a Bookmark folder successfully")
    public void addBookmarkFolderTest() throws DSException {

        browser.addUserProfile("userId1", "The User", "theUser", "12345678");

        UserProfile userProfile = helper.getUserProfile("userId1");

        assertAll("USER1 account properties",
                () -> assertEquals("The User", userProfile.getName(), "Name does not match"),
                () -> assertEquals("theUser", userProfile.getUser(), "Username does not match"),
                () -> assertEquals("12345678", userProfile.getPass(), "Password does not match"),
                () -> assertTrue(userProfile.hasEmptyRootFolder()),
                () -> assertEquals("/", userProfile.getRootFolder().getName())
        );

        assertFalse(helper.folderExists("userId1", "/Travel"));
        browser.addBookmarkFolder("userId1", "/", "Travel");
        assertTrue(helper.folderExists("userId1", "/Travel"));
    }

    @Test
    @DisplayName("getBookmarksByFolderTest: ")
    public void getBookmarksByFolderTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getBookmarksByFolder("USER_UNKNOWN", "/IA");
        }, "Should throw UserProfileNotFoundException when the user does not exists");


        browser.addUserProfile("userId1", "The User", "theUser", "12345678");
        assertFalse(helper.folderExists("userId1", "/IA"));

        assertThrows(FolderNotFoundException.class, () -> {
            browser.getBookmarksByFolder("userId1", "/IA");
        }, "Should throw FolderNotFoundException when the folder does not exists");

        browser.addBookmarkFolder("userId1", "/", "IA");
        assertTrue(helper.folderExists("userId1", "/IA"));

        browser.addBookmark("userId1", "Gemini", "https://gemini.google.com", "/IA");
        browser.addBookmark("userId1", "Claude AI", "https://claude.ai", "/IA");
        browser.addBookmark("userId1", "chat-gpt", "https://chatgpt.com", "/IA");


        assertIterable(browser.getBookmarksByFolder("userId1", "/IA"), Bookmark::getName, "Gemini", "Claude AI", "chat-gpt");
    }


    @Test
    @DisplayName("getVisitsByUserAndPageTest: Should count user visits per web page and throw exceptions for unknown user or URL")
    public void getVisitsByUserAndPageTest() throws DSException {
        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getVisitsByUserAndPage("USER_UNKNOWN", "http://www.google.com");
        }, "Should throw UserProfileNotFoundException when the user does not exists");

        CSVDataLoader.addUsers(browser);
        CSVDataLoader.openTabs(browser);
        CSVDataLoader.addDNSEntries(browser);
        CSVDataLoader.addWebPages(browser);

        assertThrows(WebPageNotFoundException.class, () -> {
            browser.getVisitsByUserAndPage("U1", "http://www.URL_UNKKOWN.com");
        }, "Should throw WebPageNotFoundException when the url does not exists");


        browser.visitWeb("U1", "tab1", "https://www.github.com/docs/api/v2",
                DateUtils.createDateTime("15-12-2027 10:00:00"));

        browser.visitWeb("U1", "tab1", "https://www.google.com/docs/api/v2",
                DateUtils.createDateTime("17-12-2027 10:00:00"));

        browser.visitWeb("U1", "tab1", "https://www.google.com/docs/api/v2",
                DateUtils.createDateTime("18-12-2027 10:00:00"));

        assertEquals(2, browser.getVisitsByUserAndPage("U1", "https://www.google.com/docs/api/v2"));
        assertEquals(1, browser.getVisitsByUserAndPage("U1", "https://www.github.com/docs/api/v2"));
        assertEquals(0, browser.getVisitsByUserAndPage("U1", "https://www.reddit.com/search?q=ds_exception"));

    }


    @Test
    @DisplayName("requestDownloadTest: Should prioritize downloads by urgency, size, dateTime, and downloadId")
    void requestDownloadTest() throws DSException {

        CSVDataLoader.addUsers(browser);

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.requestDownload("download1", "USER_UNKNOWN", "http://docs.google.com/document/d/1gcrddseO-d45yiYolqS", "pr3.zip", 122208, Browser.Urgency.HIGH, DateUtils.createDateTime("16-12-2027 22:30:00"));
        }, "Should throw UserProfileNotFoundException when the user does not exists");


        // Unordered insertions
        // (Criterion 1: Urgency) LOW priority, tiny and oldest -> should be processed LAST (7th)
        browser.requestDownload("downloadE", "U1",
                "http://docs.google.com/document/d/low_small",
                "notes.txt", 10, Browser.Urgency.LOW,
                DateUtils.createDateTime("16-12-2027 20:00:00"));

        // (Criterion 2: size) HIGH priority, largest size -> should be processed 3rd
        browser.requestDownload("downloadC", "U1",
                "http://docs.google.com/document/d/1gcrddseO-eeesd45yiYolqS",
                "pr2.zip", 12222208, Browser.Urgency.HIGH,
                DateUtils.createDateTime("16-12-2027 22:45:00"));

        // (Criterion 2: size) HIGH priority, medium size -> should be processed 2nd
        browser.requestDownload("downloadA", "U1",
                "http://docs.google.com/document/d/1gcrddseO-d45yiYolqS",
                "pr3.zip", 122208, Browser.Urgency.HIGH,
                DateUtils.createDateTime("16-12-2027 22:30:00"));

        // (Criterion 2: size) HIGH priority, smallest size (even if requested later) -> should be processed 1st
        browser.requestDownload("downloadB", "U1",
                "http://docs.google.com/document/d/high_small",
                "patch.zip", 500, Browser.Urgency.HIGH,
                DateUtils.createDateTime("16-12-2027 22:45:00"));

        // (Criterion 4: downloadId) Tie in NORMAL urgency, size=1000, dateTime=22:40 -> should be processed 6th
        browser.requestDownload("download2", "U1",
                "http://docs.google.com/document/d/norm_tie_2",
                "doc2.pdf", 1000, Browser.Urgency.NORMAL,
                DateUtils.createDateTime("16-12-2027 22:40:00"));

        // (Criterion 4: downloadId) Tie in NORMAL urgency, size=1000, dateTime=22:40 -> should be processed 5th ("download1" < "download2")
        browser.requestDownload("download1", "U1",
                "http://docs.google.com/document/d/norm_tie_1",
                "doc1.pdf", 1000, Browser.Urgency.NORMAL,
                DateUtils.createDateTime("16-12-2027 22:40:00"));

        // (Criterion 3: dateTime) Tie in NORMAL urgency and size=1000, but requested earlier (22:30) -> should be processed 4th
        browser.requestDownload("downloadD", "U1",
                "http://docs.google.com/document/d/norm_earlier",
                "doc0.pdf", 1000, Browser.Urgency.NORMAL,
                DateUtils.createDateTime("16-12-2027 22:30:00"));

        assertEquals(7, helper.numPendingDownloads("U1"));

    }


    @Test
    @DisplayName("processDownloadTest: Should process downloads in priority order (urgency, size, dateTime, ID) and throw exceptions for unknown user or empty queue")
    public void processDownloadTest() throws DSException {

        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.processDownload("USER_UNKNOWN");
        }, "Should throw UserProfileNotFoundException when the user does not exists");

        requestDownloadTest();
        assertThrows(NoPendingDownloadsException.class, () -> {
            browser.processDownload("U2");
        }, "Should throw NoPendingDownloadsException if there are no pending downloads");

        assertEquals(7, helper.numPendingDownloads("U1"));
        Download download1 = browser.processDownload("U1");
        assertEquals("downloadB", download1.getDownloadId());
        Download download2 = browser.processDownload("U1");
        assertEquals("downloadA", download2.getDownloadId());
        Download download3 = browser.processDownload("U1");
        assertEquals("downloadC", download3.getDownloadId());
        Download download4 = browser.processDownload("U1");
        assertEquals("downloadD", download4.getDownloadId());
        Download download5 = browser.processDownload("U1");
        assertEquals("download1", download5.getDownloadId());
        Download download6 = browser.processDownload("U1");
        assertEquals("download2", download6.getDownloadId());
        Download download7 = browser.processDownload("U1");
        assertEquals("downloadE", download7.getDownloadId());
        assertEquals(0, helper.numPendingDownloads("U1"));
    }


    @Test
    @DisplayName("getCompletedDownloadsTest: should return completed downloads  and throw exceptions for unknown user or empty")
    public void getCompletedDownloadsTest() throws DSException {
        assertThrows(UserProfileNotFoundException.class, () -> {
            browser.getCompletedDownloads("USER_UNKNOWN");
        }, "Should throw UserProfileNotFoundException when the user does not exists");

        processDownloadTest();

        assertThrows(NoCompletedDownloadsException.class, () -> {
            browser.getCompletedDownloads("U2");
        }, "Should throw NoCompletedDownloadsException if there are no complete downloads");

        assertEquals(7, helper.numCompletedDownloads("U1"));
        Iterator<Download> iter = browser.getCompletedDownloads("U1");

        String[] expectedUrls = {"downloadB", "downloadA", "downloadC", "downloadD", "download1", "download2","downloadE"};
        assertIterable(browser.getCompletedDownloads("U1"), Download::getDownloadId, expectedUrls);
    }

}