package uoc.ds.pr.model;

import java.time.LocalDateTime;

public class HistoryWebPage extends WebPage implements Comparable<HistoryWebPage> {
    private LocalDateTime dateTime;

    public HistoryWebPage(String url, LocalDateTime dateTime) {
        super(url);
        this.dateTime = dateTime;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public int compareTo(HistoryWebPage o) {
        return this.dateTime.compareTo(o.getDateTime());
    }
}
