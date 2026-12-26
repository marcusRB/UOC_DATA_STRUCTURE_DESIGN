package uoc.ds.pr.model;

public class Bookmark {

    private String title;
    private String url;
    private String path;
    private WebPage webPage;

    public Bookmark(String title, String url, String path) {
        this.title = title;
        this.url = url;
        this.path = path;
        this.webPage = null;
    }

    public Bookmark(String title, String url, String path, WebPage webPage) {
        this.title = title;
        this.url = url;
        this.path = path;
        this.webPage = webPage;
    }

    public void update(String title, String path) {
        this.title = title;
        this.path = path;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getName() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public WebPage getWebPage() {
        return webPage;
    }

    public void setWebPage(WebPage webPage) {
        this.webPage = webPage;
    }
}