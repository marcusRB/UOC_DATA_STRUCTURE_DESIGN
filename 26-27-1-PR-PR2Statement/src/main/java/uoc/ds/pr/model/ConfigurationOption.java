package uoc.ds.pr.model;

/**
 * User preference defined by key/value (e.g. theme = dark),
 * identified by its own id (coId).
 */
public class ConfigurationOption {

    private final String id;
    private String property;
    private String value;

    public ConfigurationOption(String id, String property, String value) {
        this.id = id;
        this.property = property;
        this.value = value;
    }

    public String getId()       { return id; }
    public String getProperty() { return property; }
    public String getValue()    { return value; }

    public void update(String property, String value) {
        this.property = property;
        this.value = value;
    }
}
