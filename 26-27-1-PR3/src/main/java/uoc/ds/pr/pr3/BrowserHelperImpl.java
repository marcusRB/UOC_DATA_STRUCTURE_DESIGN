package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.Tab;
import uoc.ds.pr.model.UserProfile;

public class BrowserHelperImpl extends uoc.ds.pr.pr2.BrowserHelperImpl implements BrowserHelper {

    private final BrowserImpl browser;

    public BrowserHelperImpl(BrowserImpl browser) {
        super(browser);
        this.browser = browser;
    }

    @Override
    public int numTabs(String userId) {
        UserProfile u = browser.findUser(userId);
        return (u != null ? u.numTabs() : 0);
    }

    @Override
    public Iterator<Tab> tabs(String userId) {
        UserProfile u = browser.findUser(userId);
        return (u != null ? u.tabs() : null);
    }

    @Override
    public boolean folderExists(String userId, String path) {
        UserProfile u = browser.findUser(userId);
        return u != null && u.getBookmarkTree().exists(path);
    }

    @Override
    public int numPendingDownloads(String userId) {
        UserProfile u = browser.findUser(userId);
        return (u != null ? u.numPendingDownloads() : 0);
    }

    @Override
    public int numCompletedDownloads(String userId) {
        UserProfile u = browser.findUser(userId);
        return (u != null ? u.numCompletedDownloads() : 0);
    }
}
