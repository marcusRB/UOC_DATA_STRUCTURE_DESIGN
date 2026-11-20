package uoc.ds.pr.model;

/**
 * Bookmark saved by a user. The URL is the identity of the
 * bookmark (PEC1, operation 2); title and path may be updated.
 */
public class Bookmark {

    private String title;
    private final String url;
    private String path;

    public Bookmark(String title, String url, String path) {
        this.title = title;
        this.url = url;
        this.path = path;
    }

    public String getTitle() { return title; }
    public String getUrl()   { return url; }
    public String getPath()  { return path; }

    /** Used when the same URL is bookmarked again (update, not insert). */
    public void update(String title, String path) {
        this.title = title;
        this.path = path;
    }
}
