package uoc.ds.pr.util;

import edu.uoc.ds.adt.helpers.Position;
import edu.uoc.ds.adt.nonlinear.GeneralTreeDelImpl;
import edu.uoc.ds.adt.sequential.LinkedList;
import edu.uoc.ds.adt.sequential.List;
import edu.uoc.ds.traversal.Iterator;
import edu.uoc.ds.traversal.Traversal;
import uoc.ds.pr.exceptions.BookmarkNotFoundException;
import uoc.ds.pr.model.Bookmark;
import uoc.ds.pr.model.Folder;

/** Folders and bookmarks of one user in a general tree (PEC2 design). */
public class BookmarkTree {

    /** Each node holds a Folder or a Bookmark. Siblings keep creation order. */
    private final GeneralTreeDelImpl<Object> tree = new GeneralTreeDelImpl<>();
    private final Position<Object> root;

    public BookmarkTree() { this("/"); }

    public BookmarkTree(String rootName) {
        root = tree.add(null, new Folder(rootName));
    }

    public Folder getRootFolder() { return (Folder) root.getElem(); }

    public String getWorkDir() { return getRootFolder().getName(); }

    public void createdFolder(String parentPath, String name) {
        if (name == null || name.isEmpty() || name.contains("/")) return;
        Position<Object> parent = createPath(parentPath);
        if (childFolder(parent, name) == null) {
            tree.add(parent, new Folder(name));
        }
    }

    public boolean exists(String path) { return find(path) != null; }

    /** Adds the bookmark to its folder. A bookmark with the same URL is replaced. */
    public void newBookMark(Bookmark bookmark) {
        remove(root, bookmark.getUrl());
        tree.add(createPath(bookmark.getPath()), bookmark);
    }

    public Bookmark getBookmark(String path, String name) {
        Position<Object> folder = find(path);
        if (folder == null) return null;
        Traversal<Object> it = tree.children(folder);
        while (it.hasNext()) {
            Object elem = it.next().getElem();
            if (elem instanceof Bookmark && ((Bookmark) elem).getName().equals(name)) {
                return (Bookmark) elem;
            }
        }
        return null;
    }

    public Bookmark getBookmarkByUrl(String url) {
        Iterator<Bookmark> it = getAllBookmarks();
        while (it.hasNext()) {
            Bookmark bookmark = it.next();
            if (bookmark.getUrl().equals(url)) return bookmark;
        }
        return null;
    }

    /** Bookmarks of the folder and of all its subfolders. */
    public Iterator<Bookmark> getBookmarks(String path) throws BookmarkNotFoundException {
        Position<Object> folder = find(path);
        if (folder == null) throw new BookmarkNotFoundException();
        List<Bookmark> result = new LinkedList<>();
        preorder(folder, result);
        if (result.isEmpty()) throw new BookmarkNotFoundException();
        return result.values();
    }

    public Iterator<Bookmark> getAllBookmarks() {
        List<Bookmark> result = new LinkedList<>();
        preorder(root, result);
        return result.values();
    }

    /** Number of nodes: root, folders and bookmarks. */
    public int size() { return tree.size(); }

    public int numBookmarks() {
        List<Bookmark> result = new LinkedList<>();
        preorder(root, result);
        return result.size();
    }

    /**
     * Preorder that lists a folder's own bookmarks before its subfolders. PEC2 says
     * creation order, but BrowserPR2Test.getAllBookmarksByUserTest expects this one.
     */
    private void preorder(Position<Object> folder, List<Bookmark> result) {
        Traversal<Object> it = tree.children(folder);
        while (it.hasNext()) {
            Object elem = it.next().getElem();
            if (elem instanceof Bookmark) result.insertEnd((Bookmark) elem);
        }
        it = tree.children(folder);
        while (it.hasNext()) {
            Position<Object> child = it.next();
            if (child.getElem() instanceof Folder) preorder(child, result);
        }
    }

    private boolean remove(Position<Object> parent, String url) {
        Traversal<Object> it = tree.children(parent);
        while (it.hasNext()) {
            Position<Object> child = it.next();
            if (child.getElem() instanceof Bookmark) {
                if (((Bookmark) child.getElem()).getUrl().equals(url)) {
                    tree.delete(parent, child);
                    return true;
                }
            } else if (remove(child, url)) {
                return true;
            }
        }
        return false;
    }

    private Position<Object> childFolder(Position<Object> parent, String name) {
        Traversal<Object> it = tree.children(parent);
        while (it.hasNext()) {
            Position<Object> child = it.next();
            if (child.getElem() instanceof Folder && ((Folder) child.getElem()).getName().equals(name)) {
                return child;
            }
        }
        return null;
    }

    private Position<Object> find(String path) {
        Position<Object> node = root;
        for (String name : path.split("/")) {
            if (name.isEmpty()) continue;
            node = childFolder(node, name);
            if (node == null) return null;
        }
        return node;
    }

    private Position<Object> createPath(String path) {
        Position<Object> node = root;
        for (String name : path.split("/")) {
            if (name.isEmpty()) continue;
            Position<Object> child = childFolder(node, name);
            node = (child != null ? child : tree.add(node, new Folder(name)));
        }
        return node;
    }
}
