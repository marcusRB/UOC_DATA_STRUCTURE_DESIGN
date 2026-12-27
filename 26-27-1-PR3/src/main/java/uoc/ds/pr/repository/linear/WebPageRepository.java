package uoc.ds.pr.repository.linear;

import edu.uoc.ds.adt.nonlinear.DictionaryAVLImpl;
import uoc.ds.pr.model.WebPage;

/** Web pages in an AVL ordered by URL (PEC2 design). */
public class WebPageRepository {

    private final DictionaryAVLImpl<String, WebPage> webPages = new DictionaryAVLImpl<>();

    public WebPage getWebPage(String url) {
        return webPages.get(url);
    }

    public void add(WebPage webPage) {
        webPages.put(webPage.getUrl(), webPage);
    }

    public int numWebPages() {
        return webPages.size();
    }
}
