package uoc.ds.pr.model;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.List;
import edu.uoc.ds.traversal.Iterator;

public class Extension {
    private final String extensionId;
    private String name;
    private String developer;
    private String packagePath;
    private String version;
    private final List<Rating> ratings = new LinkedList<>();

    public Extension(String extensionId, String name, String developer, String packagePath, String version) {
        this.extensionId = extensionId;
        update(name, developer, packagePath, version);
    }

    public void update(String name, String developer, String packagePath, String version) {
        this.name = name;
        this.developer = developer;
        this.packagePath = packagePath;
        this.version = version;
    }

    public void addRating(Rating rating) { ratings.insertEnd(rating); }
    public Iterator<Rating> getRatings() { return ratings.values(); }
    public int getNumRatings() { return ratings.size(); }

    public String getExtensionId() { return extensionId; }
    public String getName() { return name; }
    public String getDeveloper() { return developer; }
    public String getPackagePath() { return packagePath; }
    public String getVersion() { return version; }
}
