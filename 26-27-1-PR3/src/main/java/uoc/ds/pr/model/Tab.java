package uoc.ds.pr.model;

import uoc.ds.pr.pr2.NavigationHistory;

public class Tab {
    private final String id;
    private final NavigationHistory navigationHistory = new NavigationHistory();

    public Tab(String id) { this.id = id; }
    public String getId() { return id; }
    public NavigationHistory getNavigationHistory() { return navigationHistory; }
    public WebPage getCurrentPage() { return navigationHistory.getCurrentPage(); }
}
