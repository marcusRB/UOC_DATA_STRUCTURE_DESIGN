package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when the user has no bookmarks.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class NoBookmarksFoundException extends DSException {

    private static final long serialVersionUID = 1L;

    public NoBookmarksFoundException() {
        super();
    }

    public NoBookmarksFoundException(String msg) {
        super(msg);
    }
}
