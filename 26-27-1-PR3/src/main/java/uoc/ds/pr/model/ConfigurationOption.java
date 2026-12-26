package uoc.ds.pr.model;

public class ConfigurationOption {

    private String coId;
    private String property;
    private String value;

    public ConfigurationOption(String coId, String property, String value) {
        this.coId = coId;
        this.property = property;
        this.value = value;
    }

    public void update(String property, String value) {
        this.property = property;
        this.value = value;
    }

    public String getCoId() {
        return coId;
    }

    public void setCoId(String coId) {
        this.coId = coId;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}