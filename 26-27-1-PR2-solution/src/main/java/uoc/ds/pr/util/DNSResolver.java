package uoc.ds.pr.util;

import edu.uoc.ds.adt.sequential.Set;
import edu.uoc.ds.adt.sequential.SetLinkedListImpl;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.DNSEntry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DNSResolver {
    Set<DNSEntry> dnsEntrySet;

    public DNSResolver() {
        this.dnsEntrySet = new SetLinkedListImpl<>();

    }

    public void addAllDNSEntry(Set<DNSEntry> dnsEntrySet) {
        this.dnsEntrySet.union(dnsEntrySet);
    }

    public DNSEntry getDNSEntry(String host) {
        host = extractHost(host);
        Iterator<DNSEntry> it = this.dnsEntrySet.values();
        while (it.hasNext()) {
            DNSEntry entry = it.next();
            if (entry.getHost().equals(host)) {
                return entry;
            }
        }
        return null;
    }


    public void add(DNSEntry dnsEntry) {
        this.dnsEntrySet.add(dnsEntry);
    }

    private static final Pattern HOST_PATTERN = Pattern.compile("^(?:https?://)?([^/:]+)");

    public static String extractHost(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        Matcher matcher = HOST_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public int size() {
        return this.dnsEntrySet.size();
    }
}
