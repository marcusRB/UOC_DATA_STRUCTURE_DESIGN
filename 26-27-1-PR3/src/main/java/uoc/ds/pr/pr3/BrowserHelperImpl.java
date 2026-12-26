package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.Tab;
import uoc.ds.pr.model.UserProfile;

public class BrowserHelperImpl extends uoc.ds.pr.pr2.BrowserHelperImpl
        implements BrowserHelper {

    private final BrowserImpl browser;

    public BrowserHelperImpl(BrowserImpl browser) {
        super(browser);
        this.browser = browser;
    }

    @Override
    public int numTabs(String userId) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        return 0; // pendiente: u.getTabs().size() cuando existan tabs
    }

    @Override
    public Iterator<Tab> tabs(String userId) {
        return null; // pendiente: u.getTabs().values() cuando existan tabs
    }

    @Override
    public boolean folderExists(String userId, String path) {
        UserProfile u = browser.userAccountRepository.getUserAccount(userId);
        if (u == null) return false;
        try {
            browser.resolveFolderPublic(u, path);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public int numPendingDownloads(String userId) {
        return 0; // pendiente: u.getPendingDownloads().size()
    }

    @Override
    public int numCompletedDownloads(String userId) {
        return 0; // pendiente: u.getCompletedDownloads().size()
    }
}