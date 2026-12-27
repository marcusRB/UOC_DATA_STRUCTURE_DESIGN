package uoc.ds.pr.model;

/** A page visited by one user, with that user's number of visits. */
public class VisitedPage {
    private final WebPage webPage;
    private int visits;

    public VisitedPage(WebPage webPage) { this.webPage = webPage; }

    public void incVisits() { visits++; }
    public int getVisits() { return visits; }
    public WebPage getWebPage() { return webPage; }
}
