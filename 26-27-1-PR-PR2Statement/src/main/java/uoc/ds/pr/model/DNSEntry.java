package uoc.ds.pr.model;

/**
 * Entry of the DNS table: a host name and its IP address.
 * Required by DNSResolverTest (package uoc.ds.pr.model).
 */
public class DNSEntry {

    private final String host;
    private String ip;

    public DNSEntry(String host, String ip) {
        this.host = host;
        this.ip = ip;
    }

    public String getHost() { return host; }
    public String getIp()   { return ip; }
    public void setIp(String ip) { this.ip = ip; }
}
