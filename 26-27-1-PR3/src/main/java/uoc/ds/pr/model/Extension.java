package uoc.ds.pr.model;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.List;
import edu.uoc.ds.traversal.Iterator;

public class Extension {
    private String extensionId;
    private String name;
    private String packagePath;
    private String version;
    private List<Comment> comments;

    public Extension(String extensionId, String name, String packagePath, String version) {
        this.extensionId = extensionId;
        this.name = name;
        this.packagePath = packagePath;
        this.version = version;
        this.comments = new LinkedList<>();
    }


    private String developer;

    public String getDeveloper() { return developer; }
    public int getNumRatings() { throw new UnsupportedOperationException("TODO"); }

    public void update(String name, String packagePath, String version) {
        this.name = name;
        this.packagePath = packagePath;
        this.version = version;
    }

    public void addComment(String comment, UserProfile userProfile) {
        this.comments.insertEnd(new Comment(comment, userProfile));
    }

    public Iterator<Comment> getCommentsIterator() {
        return this.comments.values();
    }

    public String getExtensionId() {
        return extensionId;
    }

    public void setExtensionId(String extensionId) {
        this.extensionId = extensionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPackagePath() {
        return packagePath;
    }

    public void setPackagePath(String packagePath) {
        this.packagePath = packagePath;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public int numComments() {
        return this.comments.size();
    }
}