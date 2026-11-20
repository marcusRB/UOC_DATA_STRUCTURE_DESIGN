package uoc.ds.pr.model;

import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.traversal.Iterator;

/**
 * Extension installed by a user.
 * PEC1 (apartado d): comments are kept in a LinkedList because their number
 * is unknown and small (tens).
 */
public class Extension {

    private final String id;
    private String userId;
    private String name;
    private String packagePath;
    private String version;
    private final LinkedList<Comment> comments;

    public Extension(String id, String userId, String name, String packagePath, String version) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.packagePath = packagePath;
        this.version = version;
        this.comments = new LinkedList<>();
    }

    public String getExtensionId() { return id; }
    public String getUserId()      { return userId; }
    public String getName()        { return name; }
    public String getPackagePath() { return packagePath; }
    public String getVersion()     { return version; }

    /** Update of an already existing extension (PEC1, operation 4). */
    public void update(String userId, String name, String packagePath, String version) {
        this.userId = userId;
        this.name = name;
        this.packagePath = packagePath;
        this.version = version;
    }

    /** O(1): inserts at the end of the linked list. */
    public void addComment(Comment comment) {
        comments.insertEnd(comment);
    }

    public int numComments() {
        return comments.size();
    }

    public Iterator<Comment> comments() {
        return comments.values();
    }
}
