package uoc.ds.pr.model;

/**
 * Web page identified only by its URL (statement: "Página web
 * representada por su URL"). Two pages with the same URL are equal.
 */
public class WebPage {

    private final String url;
    /** [NEW] Number of visits; filled in only in the "most visited" results. */
    private final int visits;

    public WebPage(String url) {
        this(url, 0);
    }

    public WebPage(String url, int visits) {
        this.url = url;
        this.visits = visits;
    }

    public int getVisits() {
        return visits;
    }

    public String getUrl() {
        return url;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WebPage)) return false;
        return url.equals(((WebPage) o).url);
    }

    @Override
    public int hashCode() {
        return url.hashCode();
    }

    @Override
    public String toString() {
        return url;
    }
}
