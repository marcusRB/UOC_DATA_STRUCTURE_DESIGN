package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when the extension does not exist.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class ExtensionNotFoundException extends DSException {

    private static final long serialVersionUID = 1L;

    public ExtensionNotFoundException() {
        super();
    }

    public ExtensionNotFoundException(String msg) {
        super(msg);
    }
}
