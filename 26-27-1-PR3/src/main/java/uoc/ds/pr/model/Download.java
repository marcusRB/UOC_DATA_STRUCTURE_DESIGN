package uoc.ds.pr.model;

import uoc.ds.pr.pr3.Browser;

import java.time.LocalDateTime;

public class Download implements Comparable<Download> {
    private final String downloadId;
    private final String url;
    private final String fileName;
    private final int size;
    private final Browser.Urgency urgency;
    private final LocalDateTime dateTime;

    public Download(String downloadId, String url, String fileName, int size,
                    Browser.Urgency urgency, LocalDateTime dateTime) {
        this.downloadId = downloadId;
        this.url = url;
        this.fileName = fileName;
        this.size = size;
        this.urgency = urgency;
        this.dateTime = dateTime;
    }

    /** "Smaller" means served first: urgency (HIGH first), size, date, identifier. */
    @Override
    public int compareTo(Download o) {
        int result = urgency.compareTo(o.urgency);
        if (result == 0) result = Integer.compare(size, o.size);
        if (result == 0) result = dateTime.compareTo(o.dateTime);
        if (result == 0) result = downloadId.compareTo(o.downloadId);
        return result;
    }

    public String getDownloadId() { return downloadId; }
    public String getUrl() { return url; }
    public String getFileName() { return fileName; }
    public int getSize() { return size; }
    public Browser.Urgency getUrgency() { return urgency; }
    public LocalDateTime getDateTime() { return dateTime; }
}
