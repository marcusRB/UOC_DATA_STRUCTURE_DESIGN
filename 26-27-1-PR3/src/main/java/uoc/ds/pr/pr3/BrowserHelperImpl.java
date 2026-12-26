// src/main/java/uoc/ds/pr/pr3/BrowserHelperImpl.java
package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.Tab;

public class BrowserHelperImpl extends uoc.ds.pr.pr2.BrowserHelperImpl
        implements BrowserHelper {

    private final BrowserImpl browser;

    public BrowserHelperImpl(BrowserImpl browser) {
        super(browser);
        this.browser = browser;
    }

    @Override public int numTabs(String userId) {
        throw new UnsupportedOperationException();
    }
    @Override public Iterator<Tab> tabs(String userId) {
        throw new UnsupportedOperationException();
    }
    @Override public boolean folderExists(String userId, String path) {
        throw new UnsupportedOperationException();
    }
    @Override public int numPendingDownloads(String userId) {
        throw new UnsupportedOperationException();
    }
    @Override public int numCompletedDownloads(String userId) {
        throw new UnsupportedOperationException();
    }
}