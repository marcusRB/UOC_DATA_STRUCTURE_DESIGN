package uoc.ds.pr.util;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.Set;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.DNSResolverException;
import uoc.ds.pr.model.DNSEntry;

/**
 * DNS table of the browser: host -> IP.
 * Additional structure not present in PEC1 (justified in the readme):
 * visitWeb must fail when the host of the URL has no DNS entry.
 * A LinkedList is used (sequential structures only): the table size is
 * unknown a priori, search is O(D), insertion O(1).
 */
public class DNSResolver {

    private final LinkedList<DNSEntry> entries = new LinkedList<>();

    /** Adds an entry. Repeated hosts are kept (the table counts every registration). O(1). */
    public void add(DNSEntry entry) {
        entries.insertEnd(entry);
    }


    /** Adds every entry of a Set (used by DNSResolverTest). */
    public void addAllDNSEntry(Set<DNSEntry> newEntries) {
        Iterator<DNSEntry> it = newEntries.values();
        while (it.hasNext()) add(it.next());
    }

    /**
     * @return the entry of the host, or null if it is not registered.
     * If the host was registered more than once, the most recent registration wins. O(D).
     */
    public DNSEntry getDNSEntry(String host) {
        if (host == null) return null;
        DNSEntry found = null;
        Iterator<DNSEntry> it = entries.values();
        while (it.hasNext()) {
            DNSEntry e = it.next();
            if (e.getHost().equalsIgnoreCase(host)) found = e;   // keep the last match
        }
        return found;
    }

    /** @throws DNSResolverException if the host is not registered */
    public String resolve(String host) throws DNSResolverException {
        DNSEntry e = getDNSEntry(host);
        if (e == null) throw new DNSResolverException("No DNS entry for host: " + host);
        return e.getIp();
    }

    public int numEntries() {
        return entries.size();
    }

    /**
     * Extracts the host of a URL without java.net or Java collections:
     * "https://user@www.uoc.edu:8080/a?b#c" -> "www.uoc.edu".
     */
    public static String extractHost(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        String s = url.trim();
        int scheme = s.indexOf("://");
        if (scheme >= 0) s = s.substring(scheme + 3);
        int end = s.length();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/' || c == '?' || c == '#') { end = i; break; }
        }
        s = s.substring(0, end);
        int at = s.lastIndexOf('@');
        if (at >= 0) s = s.substring(at + 1);
        int colon = s.indexOf(':');
        if (colon >= 0) s = s.substring(0, colon);
        return s;
    }
}
