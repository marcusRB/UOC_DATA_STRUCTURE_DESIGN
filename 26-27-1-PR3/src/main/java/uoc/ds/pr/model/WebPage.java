package uoc.ds.pr.model;

public class WebPage {
    private String url;
    private int visits;


    public WebPage(String url) {
        this.url = url;
        this.visits = 0;
    }

    private String title;
    private String domain;

    public void update(String title, String domain) {
        this.title = title;
        this.domain = domain;
    }

    public String getTitle() { return title; }
    public String getDomain() { return domain; }

    public String getUrl() {
        return url;
    }

    public void incVisits() {
        this.visits++;
    }

    public int getVisits() {
        return visits;
    }
}
