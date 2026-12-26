package uoc.ds.pr.pr2;

import uoc.ds.pr.model.WebPage;
import uoc.ds.pr.util.StackLinkedList;

public class NavigationHistory {

        private final StackLinkedList<WebPage> backStack;
        private final StackLinkedList<WebPage> forwardStack;
        private WebPage currentPage;

        public NavigationHistory() {
            this.backStack = new StackLinkedList<>();
            this.forwardStack = new StackLinkedList<>();
            this.currentPage = null;
        }

        public void visit(String url) {
            visit(new WebPage(url));
        }

        public void visit(WebPage webPage) {
            if (this.currentPage != null) {
                this.backStack.push(this.currentPage);
            }
            this.currentPage = webPage;
            this.clearForwardStack();
        }

        public WebPage back() {
            if (this.backStack.isEmpty()) {
                return null;
            }
            this.forwardStack.push(this.currentPage);
            this.currentPage = this.backStack.pop();
            return this.currentPage;
        }

        public WebPage forward() {
            if (this.forwardStack.isEmpty()) {
                return null;
            }
            this.backStack.push(this.currentPage);
            this.currentPage = this.forwardStack.pop();
            return this.currentPage;
        }

        private void clearForwardStack() {
            while (!this.forwardStack.isEmpty()) {
                this.forwardStack.pop();
            }
        }

        public WebPage getCurrentPage() {
            return this.currentPage;
        }
/*
        public boolean canGoBack() {
            return !this.backStack.isEmpty();
        }

        public boolean canGoForward() {
            return !this.forwardStack.isEmpty();
        }*/
}
