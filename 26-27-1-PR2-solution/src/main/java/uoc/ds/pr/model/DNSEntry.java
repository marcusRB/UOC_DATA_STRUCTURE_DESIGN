package uoc.ds.pr.model;

public class DNSEntry {
    private String host;
    private String ip;

    public DNSEntry(String host, String ip) {
        this.host = host;
        this.ip = ip;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        DNSEntry dnsEntry = (DNSEntry) o;
        return dnsEntry.getHost().equals(this.getHost()) && dnsEntry.getIp().equals(this.getIp());
    }
}
