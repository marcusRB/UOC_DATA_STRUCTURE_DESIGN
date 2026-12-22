package uoc.ds.pr.pr3;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.Tab;

public interface  BrowserHelper extends uoc.ds.pr.pr2.BrowserHelper {

    int numTabs(String userId);

    Iterator<Tab> tabs(String userId);

    boolean folderExists(String userId, String path);

    int numPendingDownloads(String userId);
    int numCompletedDownloads(String userId);
}

