package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when the user has no browsing history.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class NoHistoryFoundException extends DSException {

    private static final long serialVersionUID = 1L;

    public NoHistoryFoundException() {
        super();
    }

    public NoHistoryFoundException(String msg) {
        super(msg);
    }
}
