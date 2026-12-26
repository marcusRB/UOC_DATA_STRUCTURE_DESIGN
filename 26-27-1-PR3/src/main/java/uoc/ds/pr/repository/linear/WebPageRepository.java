package uoc.ds.pr.repository.linear;

import edu.uoc.ds.adt.sequential.Set;
import edu.uoc.ds.adt.sequential.SetLinkedListImpl;
import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.model.WebPage;

public class WebPageRepository {
    Set<WebPage> webPageSet = null;

    public WebPageRepository() {
        this.webPageSet = new SetLinkedListImpl<>();
    }


    public  WebPage getWebPage(String url) {
        Iterator<WebPage> it = this.webPageSet.values();
        while (it.hasNext()) {
            WebPage webPage = it.next();
            if (webPage.getUrl().equals(url)) {
                return webPage;
            }
        }
        return null;
    }

    public void add(WebPage webPage) {
        this.webPageSet.add(webPage);
    }

    public int numWebPages() {
        return webPageSet.size();
    }
}
