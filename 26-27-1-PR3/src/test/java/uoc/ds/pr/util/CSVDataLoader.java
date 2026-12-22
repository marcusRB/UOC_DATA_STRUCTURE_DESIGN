package uoc.ds.pr.util;

import uoc.ds.pr.exceptions.DSException;
import uoc.ds.pr.pr3.Browser;

public class CSVDataLoader {

    public static void addUsers(Browser browser) throws DSException {
        CSVUtil.addDataSource("/user_accounts.csv",
                new String[]{"userId", "name", "user", "pass"},
                browser,
                (b, v) -> b.addUserProfile(v[0], v[1], v[2], v[3])
        );
    }

    public static void addBookmarks(Browser browser) throws DSException {
        CSVUtil.addDataSource("/bookmarks.csv",
                new String[]{"userId", "title", "url", "path"},
                browser,
                (b, v) -> b.addBookmark(v[0], v[1], v[2], v[3])
        );
    }

    public static void addVisitsWeb(Browser browser) throws DSException {
        CSVUtil.addDataSource("/web_visits.csv",
                new String[]{"userId", "tabId", "url", "dateTime"},
                browser,
                (b, v) -> {
                    try {
                        b.visitWeb(v[0], v[1], v[2],DateUtils.createDateTime(v[3]));
                    } catch (DSException e) {
                        throw new RuntimeException(e);
                    }
                }
        );
    }

    public static void addDNSEntries(Browser browser) throws DSException  {
        CSVUtil.addDataSource("/dns_entries.csv",
                new String[]{"host", "ip"},
                browser,
                (b, v) -> {
                        b.getHelper().addDNSEntry(v[0], v[1]);
                }
        );
    }

    public static void addWebPages(Browser browser) throws DSException {
        CSVUtil.addDataSource("/web_pages.csv",
                new String[]{"url", "title", "domain"},
                browser,
                (b, v) -> {
                    b.addWebPage(v[0], v[1], v[2]);
                }
        );
    }

    public static void addFolders(Browser browser) throws DSException  {
        CSVUtil.addDataSource("/folders.csv",
                new String[]{"userId", "path", "name"},
                browser,
                (b, v) -> {
                    b.addBookmarkFolder(v[0], v[1], v[2]);
                }
        );
    }

    public static void addCertifiedExtensions(Browser browser) throws DSException  {
        CSVUtil.addDataSource("/certified_extensions.csv",
                new String[]{"extensionId","name","developer","packagePath","version"},
                browser,
                (b, v) -> {
                    b.addCertifiedExtension(v[0], v[1], v[2], v[3], v[4]);
                }
        );
    }

    public static void openTabs(Browser browser) throws DSException {
        CSVUtil.addDataSource("/tabs.csv",
                new String[]{"userId","tabId"},
                browser,
                (b, v) -> {
                    b.openTab(v[0], v[1]);
                }
        );
    }
}