package uoc.ds.pr.pr2;

import uoc.ds.pr.model.*;

public class BrowserHelperImpl implements BrowserHelper {

    private BrowserPR2Impl browser;

    public BrowserHelperImpl(BrowserPR2Impl browser) {
        this.browser = browser;
    }

    @Override
    public UserProfile getUserProfile(String id) {
        return browser.userAccountRepository.getUserAccount(id);
    }

    @Override
    public int numUserProfiles() {
        return browser.userAccountRepository.numUserAccounts();
    }

    @Override
    public int numBookmarksByUser(String id) {
        UserProfile u = browser.userAccountRepository.getUserAccount(id);
        return (u != null ? u.numBookmarks() : 0);
    }

    @Override
    public Bookmark getBookmark(String userId, String url) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return (u != null ? u.getBookmark(url) : null);
    }

    @Override
    public ConfigurationOption getConfigurationOption(String userId, String co) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return (u != null ? u.getConfigurationOption(co) : null);
    }

    @Override
    public int numConfigurationOptionsByUser(String userId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return (u != null ? u.numConfigurationOptions() : 0);
    }

    @Override
    public int numExtensions() {
        return browser.extensionRepository.numExtensions();
    }

    @Override
    public int numExtensionsByUser(String userId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return (u != null ? u.numExtensions() : 0);
    }

    @Override
    public Extension getExtension(String extensionId) {
        return browser.extensionRepository.getExtension(extensionId);
    }

    @Override
    public int numRatingsByExtension(String extensionId) {
        Extension e = browser.extensionRepository.getExtension(extensionId);
        return (e != null ? e.numComments() : 0);
    }

    @Override
    public int numHistoryByUser(String userId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return (u != null ? u.numHistory() : 0);
    }

    @Override
    public String getLastVisitedWeb(String userId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        if (u == null) return null;
        WebPage p = u.lastVisitWeb();
        return (p != null ? p.getUrl() : null);
    }

    @Override
    public WebPage getCurrentWebPage(String userId, String tabId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        if (u == null) return null;
        // UserProfile aún no tiene tabs; fallback a la página actual de navegación
        return u.getCurrentPage();
    }

    @Override
    public void addDNSEntry(String host, String ip) {
        browser.dnsResolver.add(new DNSEntry(host, ip));
    }

    @Override
    public int numDNSEntries() {
        return browser.dnsResolver.size();
    }

    @Override
    public int numWebPages() {
        return browser.webPageRepository.numWebPages();
    }

    @Override
    public WebPage getWebPage(String url) {
        return browser.webPageRepository.getWebPage(url);
    }
}