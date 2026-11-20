package uoc.ds.pr.model;

import java.time.LocalDateTime;

/**
 * One entry of a user's history: a concrete access of the user
 * to a {@link WebPage} at a given date and time (PEC1: "Página de historial").
 */
public class HistoryWebPage implements Comparable<HistoryWebPage> {

    private final WebPage webPage;
    private final LocalDateTime dateTime;

    public HistoryWebPage(WebPage webPage, LocalDateTime dateTime) {
        this.webPage = webPage;
        this.dateTime = dateTime;
    }

    public WebPage getWebPage() {
        return webPage;
    }

    public String getUrl() {
        return webPage.getUrl();
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /** Natural order = access date, needed by OrderedLinkedList. */
    @Override
    public int compareTo(HistoryWebPage other) {
        return dateTime.compareTo(other.dateTime);
    }
}
