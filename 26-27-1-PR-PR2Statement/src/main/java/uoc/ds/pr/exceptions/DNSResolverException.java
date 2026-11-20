package uoc.ds.pr.exceptions;

/**
 * Checked exception thrown when no DNS entry is registered for the host.
 * Declared in the Browser interface; the statement requires every exception
 * to inherit from the provided {@link DSException}.
 */
public class DNSResolverException extends DSException {

    private static final long serialVersionUID = 1L;

    public DNSResolverException() {
        super();
    }

    public DNSResolverException(String msg) {
        super(msg);
    }
}

