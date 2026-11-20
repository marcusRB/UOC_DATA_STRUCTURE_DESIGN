package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when the user profile does not exist.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class UserProfileNotFoundException extends DSException {

    private static final long serialVersionUID = 1L;

    public UserProfileNotFoundException() {
        super();
    }

    public UserProfileNotFoundException(String msg) {
        super(msg);
    }
}
