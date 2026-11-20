package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when no web page has been visited.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class NoWebPagesFoundException extends DSException {

    private static final long serialVersionUID = 1L;

    public NoWebPagesFoundException() {
        super();
    }

    public NoWebPagesFoundException(String msg) {
        super(msg);
    }
}
