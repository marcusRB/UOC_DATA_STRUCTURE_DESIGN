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
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(id);
        return (userAccount!=null?userAccount.numBookmarks():null);
    }


    @Override
    public Bookmark getBookmark(String userId, String url) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);

        return (userAccount!=null?userAccount.getBookmark(url):null);
    }


    @Override
    public ConfigurationOption getConfigurationOption(String userId, String co) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);

        return (userAccount!=null?userAccount.getConfigurationOption(co):null);
    }

    @Override
    public int numConfigurationOptionsByUser(String userId) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);
        return (userAccount!=null?userAccount.numConfigurationOptions():null);

    }

    @Override
    public int numExtensions() {
        return browser.extensionRepository.numExtensions();
    }

    @Override
    public int numExtensionsByUser(String userId) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);
        return (userAccount!=null?userAccount.numExtensions():null);
    }

    @Override
    public Extension getExtension(String extensionId) {
        Extension extension = browser.extensionRepository.getExtension(extensionId);
        return extension;
    }

    @Override
    public int numCommentsByExtension(String extensionId) {
        Extension extension = browser.extensionRepository.getExtension(extensionId);
        return (extension!=null?extension.numComments():0);
    }

    @Override
    public int numHistoryByUser(String userId) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);
        return (userAccount!=null?userAccount.numHistory():0);
    }

    @Override
    public String getLastVisitedWeb(String userId) {
        WebPage webPage = null;
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);
        if (userAccount!=null) {
            webPage = userAccount.lastVisitWeb();
        }
        return (webPage!=null?webPage.getUrl():null);
    }

    @Override
    public WebPage getCurrentWeb(String userId) {
        UserProfile userAccount = browser.userAccountRepository.getUserAccount(userId);
        return (userAccount!=null?userAccount.getCurrentPage():null);
    }


    @Override
    public  void addDNSEntry(String host, String ip) {
        browser.dnsResolver.add(new DNSEntry(host, ip));
    }

    @Override
    public int numDNSEntries() {
       return  browser.dnsResolver.size();
    }

    @Override
    public WebPage getWebPage(String url) {
        return browser.getPages().getOrNull(url);
    }

    @Override
    public WebPage getCurrentWebPage(String userId, String tabId) {
        UserProfile u = browser.getUsers().getOrNull(userId);
        if (u == null) return null;
        Tab tab = u.getTabs().get(tabId);
        if (tab == null || tab.getCurrentUrl() == null) return null;
        return browser.getPages().getOrNull(tab.getCurrentUrl());
    }

}