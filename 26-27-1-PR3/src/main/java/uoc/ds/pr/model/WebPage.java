package uoc.ds.pr.model;

public class WebPage {
    private String url;
    private int visits;


    public WebPage(String url) {
        this.url = url;
        this.visits = 0;
    }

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
