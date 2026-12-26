package uoc.ds.pr.util;

import edu.uoc.ds.traversal.Iterator;
import uoc.ds.pr.exceptions.BookmarkNotFoundException;
import uoc.ds.pr.model.Bookmark;

public class BookmarkTree {
    public BookmarkTree() { }
    public BookmarkTree(String rootName) { }
    public String getWorkDir() { throw new UnsupportedOperationException("TODO"); }
    public void createdFolder(String parentPath, String name) { throw new UnsupportedOperationException("TODO"); }
    public boolean exists(String path) { throw new UnsupportedOperationException("TODO"); }
    public void newBookMark(Bookmark bookmark) { throw new UnsupportedOperationException("TODO"); }
    public Bookmark getBookmark(String path, String name) { throw new UnsupportedOperationException("TODO"); }
    public Iterator<Bookmark> getBookmarks(String path) throws BookmarkNotFoundException { throw new UnsupportedOperationException("TODO"); }
    public Iterator<Bookmark> getAllBookmarks() { throw new UnsupportedOperationException("TODO"); }
    public int size() { throw new UnsupportedOperationException("TODO"); }
    public int numBookmarks() { throw new UnsupportedOperationException("TODO"); }
}
