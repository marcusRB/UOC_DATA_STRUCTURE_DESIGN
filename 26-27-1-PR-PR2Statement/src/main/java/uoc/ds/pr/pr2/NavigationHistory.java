package uoc.ds.pr.pr2;

import edu.uoc.ds.adt.sequential.Stack;
import uoc.ds.pr.model.WebPage;
import uoc.ds.pr.util.StackLinkedList;

/**
 * Back/forward navigation of ONE user (PEC1 apartado 2.b): two
 * dynamic stacks plus the current page. Required by NavigationHistoryTest,
 * which lives in the same package (uoc.ds.pr.pr2) and needs no import.
 *
 * visit   : current -> back stack, new page = current, forward stack discarded
 * back    : current -> forward stack, top of back stack = current
 * forward : current -> back stack, top of forward stack = current
 * All operations are O(1).
 */
public class NavigationHistory {

    private final Stack<WebPage> backStack = new StackLinkedList<>();
    private Stack<WebPage> forwardStack = new StackLinkedList<>();
    private WebPage currentPage;

    public void visit(String url) {
        visit(new WebPage(url));
    }

    public void visit(WebPage page) {
        if (currentPage != null) backStack.push(currentPage);
        currentPage = page;
        forwardStack = new StackLinkedList<>();     // a new visit discards "forward"
    }

    /** @return the new current page, or null if there is no previous page */
    public WebPage back() {
        if (backStack.isEmpty()) return null;
        forwardStack.push(currentPage);
        currentPage = backStack.pop();
        return currentPage;
    }

    /** @return the new current page, or null if there is no page to go forward to */
    public WebPage forward() {
        if (forwardStack.isEmpty()) return null;
        backStack.push(currentPage);
        currentPage = forwardStack.pop();
        return currentPage;
    }

    public WebPage getCurrentPage() {
        return currentPage;
    }
}
