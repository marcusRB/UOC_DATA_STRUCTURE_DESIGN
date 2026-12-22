package uoc.ds.pr.pr3;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uoc.ds.pr.exceptions.*;
import uoc.ds.pr.model.WebPage;
import uoc.ds.pr.util.CSVDataLoader;
import uoc.ds.pr.util.DateUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static uoc.ds.pr.util.BrowserHelperTest.assertIterable;

public class BrowserPR3PlusTest {

    protected Browser browser;
    protected BrowserHelper helper;

    // URLs representing the 8 Web nodes
    private static final String GOOGLE = "https://www.google.com";
    private static final String UOC = "https://www.uoc.edu";
    private static final String YOUTUBE = "https://www.youtube.com";
    private static final String LINKEDIN = "https://www.linkedin.com";
    private static final String GMAIL = "https://mail.google.com";
    private static final String WIKIPEDIA = "https://www.wikipedia.org";
    private static final String GITHUB = "https://www.github.com";
    private static final String GITLAB = "https://www.gitlab.com";

    /*
                       ┌─────┐         ┌──────────┐         ┌───────────┐
                 ┌─12─► UOC  ├────9────► LinkedIn ├────7────► Wikipedia │
                 │     └──┬──┘         └──┬────▲──┘         └─────┬─────┘
                 │        │               │    │                  │
        ┌────────┴─┐      1               4    2                  6
        │  Google  │      │               │    │                  │
        └──┬────▲──┘      │               │    │                  │
           │    │         │               │    │                  │
           5    3         │               │    │                  │
           │    │         ▼               ▼    │                  ▼
           │    │   ┌───-──────┐       ┌───────┴─┐           ┌────────┐      ┌────────┐
           │    └───┤ YouTube  │       │  Gmail  │           │ GitHub ├──2───► GitLab │
           └────────►          │       └─────────┘           └────────┘      └────────┘
                    └────────-─┘
    */

    private void addTransitions(String tabId, String fromUrl, String toUrl, int weight) throws DSException {
        for (int i = 0; i < weight; i++) {
            String newTabId = tabId + "- "+i;
            browser.openTab("U1", newTabId);
            LocalDateTime t1 = DateUtils.createDateTime("15-12-2027 10:00:00").plusSeconds(5);
            LocalDateTime t2 = t1.plusSeconds(3600);
            browser.visitWeb("U1", newTabId, fromUrl, t1);
            browser.visitWeb("U1", newTabId, toUrl, t2);
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        this.browser = new BrowserImpl();
        this.helper = this.browser.getHelper();

        browser.addUserProfile("U1","user1","user1", "12345");

        browser.getHelper().addDNSEntry("www.google.com", "142.250.184.1");
        browser.getHelper().addDNSEntry("www.uoc.edu", "193.144.2.1");
        browser.getHelper().addDNSEntry("www.youtube.com", "142.250.184.2");
        browser.getHelper().addDNSEntry("www.linkedin.com", "13.107.42.14");
        browser.getHelper().addDNSEntry("mail.google.com", "142.250.184.3");
        browser.getHelper().addDNSEntry("www.wikipedia.org", "185.15.58.224");
        browser.getHelper().addDNSEntry("www.github.com", "140.82.121.4");
        browser.getHelper().addDNSEntry("www.gitlab.com", "172.65.251.78");

        // Create the 8 Web nodes: addWebPage(url, title, domain)
        browser.addWebPage(GOOGLE, "Google", "www.google.com");
        browser.addWebPage(UOC, "UOC", "www.uoc.edu");
        browser.addWebPage(YOUTUBE, "YouTube", "www.youtube.com");
        browser.addWebPage(LINKEDIN, "LinkedIn", "www.linkedin.com");
        browser.addWebPage(GMAIL, "Gmail", "mail.google.com");
        browser.addWebPage(WIKIPEDIA, "Wikipedia", "www.wikipedia.org");
        browser.addWebPage(GITHUB, "GitHub", "www.github.com");
        browser.addWebPage(GITLAB, "GitLab", "www.gitlab.com");

        // Create the 10 weighted directed edges
        addTransitions("tab01", GOOGLE, UOC, 12);
        addTransitions("tab02", GOOGLE, YOUTUBE, 5);
        addTransitions("tab03", YOUTUBE, GOOGLE, 3);
        addTransitions("tab04", UOC, YOUTUBE, 1);
        addTransitions("tab05", UOC, LINKEDIN, 9);
        addTransitions("tab06", LINKEDIN, GMAIL, 4);
        addTransitions("tab07", GMAIL, LINKEDIN, 2);
        addTransitions("tab08", LINKEDIN, WIKIPEDIA, 7);
        addTransitions("tab09", WIKIPEDIA, GITHUB, 6);
        addTransitions("tab10", GITHUB, GITLAB, 2);
    }

    @AfterEach
    public void tearDown() {
        this.browser = null;
    }

    @Test
    @DisplayName("getNextPagesTest: Should return direct outgoing pages and throw exceptions for unknown or terminal pages")
    public void getNextPagesTest() throws DSException {
        assertThrows(WebPageNotFoundException.class, () ->
                        browser.getNextPages("https://www.unknown.com"),
                "Should throw WebPageNotFoundException when the URL does not exist");

        // Google -> {UOC, YouTube}
        assertIterable(browser.getNextPages(GOOGLE), WebPage::getUrl, UOC, YOUTUBE);

        // UOC -> {YouTube, LinkedIn}
        assertIterable(browser.getNextPages(UOC), WebPage::getUrl, YOUTUBE, LINKEDIN);

        // YouTube -> {Google}
        assertIterable(browser.getNextPages(YOUTUBE), WebPage::getUrl,GOOGLE);

        // LinkedIn -> {Gmail, Wikipedia}
        assertIterable(browser.getNextPages(LINKEDIN), WebPage::getUrl, GMAIL, WIKIPEDIA);

        // Gmail -> {LinkedIn}
        assertIterable(browser.getNextPages(GMAIL), WebPage::getUrl, LINKEDIN);

        // Wikipedia -> {GitHub}
        assertIterable(browser.getNextPages(WIKIPEDIA), WebPage::getUrl, GITHUB);

        // GitHub -> {GitLab}
        assertIterable(browser.getNextPages(GITHUB), WebPage::getUrl, GITLAB);

        // GitLab has no outgoing transitions
        assertThrows(NoNextPagesException.class, () ->
                        browser.getNextPages(GITLAB),
                "Should throw NoNextPagesException when the page has no next pages");
    }


    @Test
    @DisplayName("getMostFrequentNextPageTest: Should return the next page with the highest transition weight")
    public void getMostFrequentNextPageTest() throws DSException {
        assertThrows(WebPageNotFoundException.class, () ->
                        browser.getMostFrequentNextPage("https://www.unknown.com"),
                "Should throw WebPageNotFoundException when the URL does not exist");

        // Google: UOC (12) > YouTube (5)
        assertEquals(UOC, browser.getMostFrequentNextPage(GOOGLE).getUrl());

        // UOC: LinkedIn (9) > YouTube (1)
        assertEquals(LINKEDIN, browser.getMostFrequentNextPage(UOC).getUrl());

        // LinkedIn: Wikipedia (7) > Gmail (4)
        assertEquals(WIKIPEDIA, browser.getMostFrequentNextPage(LINKEDIN).getUrl());

        // Single outgoing edges
        assertEquals(GOOGLE, browser.getMostFrequentNextPage(YOUTUBE).getUrl());
        assertEquals(LINKEDIN, browser.getMostFrequentNextPage(GMAIL).getUrl());
        assertEquals(GITHUB, browser.getMostFrequentNextPage(WIKIPEDIA).getUrl());
        assertEquals(GITLAB, browser.getMostFrequentNextPage(GITHUB).getUrl());

        // GitLab has no outgoing transitions
        assertThrows(NoNextPagesException.class, () ->
                        browser.getMostFrequentNextPage(GITLAB),
                "Should throw NoNextPagesException when the page has no next pages");
    }

    @Test
    @DisplayName("getSuggestedPagesTest: Should return unique pages at distance 2 excluding self and direct neighbors")
    public void getSuggestedPagesTest() throws DSException {
        assertThrows(WebPageNotFoundException.class, () ->
                        browser.getSuggestedPages("https://www.unknown.com"),
                "Should throw WebPageNotFoundException when the URL does not exist");

        // From Google: dist 2 via UOC->{YouTube, LinkedIn}, via YouTube->{Google}
        // Excluding self (Google) and direct (UOC, YouTube) => {LinkedIn}
        assertIterable(browser.getSuggestedPages(GOOGLE), WebPage::getUrl, LINKEDIN);

        // From UOC: dist 2 via YouTube->{Google}, via LinkedIn->{Gmail, Wikipedia} => {Google, Gmail, Wikipedia}
        assertIterable(browser.getSuggestedPages(UOC), WebPage::getUrl, GOOGLE, GMAIL, WIKIPEDIA);

        // From YouTube: dist 2 via Google->{UOC, YouTube} -> exclude self (YouTube) => {UOC}
        assertIterable(browser.getSuggestedPages(YOUTUBE), WebPage::getUrl, UOC);

        // From LinkedIn: dist 2 via Gmail->{LinkedIn}, via Wikipedia->{GitHub} -> exclude self (LinkedIn) => {GitHub}
        assertIterable(browser.getSuggestedPages(LINKEDIN), WebPage::getUrl, GITHUB);

        // From Gmail: dist 2 via LinkedIn->{Gmail, Wikipedia} -> exclude self (Gmail) => {Wikipedia}
        assertIterable(browser.getSuggestedPages(GMAIL), WebPage::getUrl, WIKIPEDIA);

        // From Wikipedia: dist 2 via GitHub->{GitLab} => {GitLab}
        assertIterable(browser.getSuggestedPages(WIKIPEDIA), WebPage::getUrl, GITLAB);

        // GitHub only reaches GitLab (distance 1); GitLab has no outgoing edges
        assertThrows(NoSuggestedPagesException.class, () ->
                        browser.getSuggestedPages(GITHUB),
                "Should throw NoSuggestedPagesException when there are no suggested pages at distance 2");

        // GitLab has no outgoing edges at all
        assertThrows(NoSuggestedPagesException.class, () ->
                        browser.getSuggestedPages(GITLAB),
                "Should throw NoSuggestedPagesException when the page has no outgoing transitions");
    }


    @Test
    @DisplayName("getPreviousPagesTest: Should return pages with direct incoming edges to a URL")
    public void getPreviousPagesTest() throws DSException {
        assertThrows(WebPageNotFoundException.class, () ->
                        browser.getPreviousPages("https://www.unknown.com"),
                "Should throw WebPageNotFoundException when the URL does not exist");

        // Google <- {YouTube}
        assertIterable(browser.getPreviousPages(GOOGLE), WebPage::getUrl, YOUTUBE);

        // UOC <- {Google}
        assertIterable(browser.getPreviousPages(UOC), WebPage::getUrl, GOOGLE);

        // YouTube <- {Google, UOC}
        assertIterable(browser.getPreviousPages(YOUTUBE), WebPage::getUrl, GOOGLE, UOC);

        // LinkedIn <- {UOC, Gmail}
        assertIterable(browser.getPreviousPages(LINKEDIN), WebPage::getUrl, UOC, GMAIL);

        // Gmail <- {LinkedIn}
        assertIterable(browser.getPreviousPages(GMAIL), WebPage::getUrl, LINKEDIN);

        // Wikipedia <- {LinkedIn}
        assertIterable(browser.getPreviousPages(WIKIPEDIA), WebPage::getUrl, LINKEDIN);

        // GitHub <- {Wikipedia}
        assertIterable(browser.getPreviousPages(GITHUB), WebPage::getUrl, WIKIPEDIA);

        // GitLab <- {GitHub}
        assertIterable(browser.getPreviousPages(GITLAB), WebPage::getUrl, GITHUB);
    }
}
