package uoc.ds.pr.util;

import uoc.ds.pr.exceptions.DSException;
import uoc.ds.pr.pr3.Browser;
import uoc.ds.pr.pr3.BrowserImpl;

public class FactoryBrowser {

    public static Browser getComputerProjects() throws DSException {
        Browser browser;
        browser = new BrowserImpl();
        return browser;
    }



}