# Web Browser Simulator - PR3

- **student:** Marco Russo
- **email:** mrussorb@uoc.edu

Data Structures Design (UOC, 2026-1). Java implementation of the `Browser` ADT on top of the
course library `DSLib 2.1-8`. PR3 is the third, evolutionary step of the project: it starts from the
PR2 code and implements the cloud version of the browser specified in PEC2 (tabs, certified
extensions with ratings, bookmark folders, download manager, rankings and page transitions).

## 1. Scope of the delivery

Implemented in `uoc.ds.pr.pr3.BrowserImpl` (which extends the PR2 implementation `BrowserPR2Impl`)
and `BrowserHelperImpl`:

- **Mandatory operations (1-12):** `addWebPage`, `addCertifiedExtension`, `openTab`, `closeTab`,
  `addBookmarkFolder`, `getBookmarksByFolder`, `getVisitsByUserAndPage`, `requestDownload`,
  `processDownload`, `getCompletedDownloads`, `getRatingsByExtension`, `getTop10MostRatedExtensions`.
- **Optional operations (13-16):** `getNextPages`, `getMostFrequentNextPage`, `getSuggestedPages`,
  `getPreviousPages`.
- **PR2 operations changed by the PR3 base:** `visitWeb`, `backWeb` and `forwardWeb` now work per tab;
  `installExtension`, `rateExtension` and `getTop10MostVisitedWebs` replace the PR1/PR2 ones;
  `addBookmark` requires an existing folder.
- **Exceptions:** all of them extend the provided `DSException`.

The interfaces (`pr2` and `pr3` `Browser` / `BrowserHelper`) and `src/test` were not modified.
All the provided tests pass, and no `java.util` collection forbidden by `ArchitectureTest` is used.

## 2. Data structures (PEC1/PEC2 official design)

| Element | Structure | Reason |
|---|---|---|
| User profiles | `HashTable`, keyed by id | very large but bounded (10,000) and accessed by id: O(1) |
| Web pages, certified extensions | `DictionaryAVLImpl`, keyed by URL / id | large and unbounded growth: O(log n) |
| History of a user | `OrderedLinkedList` (by date) | inserted in date order, traversed completely |
| Visits of a user per page | `DictionaryAVLImpl<URL, VisitedPage>` + pointer to the most visited page | O(log n) counter, O(1) most visited |
| Tabs of a user | `LinkedList<Tab>`; each `Tab` has a `NavigationHistory` (two `StackLinkedList` + current page) | tens of tabs; independent back/forward |
| Bookmarks and folders | general tree (`GeneralTreeDelImpl`) wrapped in `BookmarkTree` | folder hierarchy |
| Pending downloads | `PriorityQueue` (urgency, size, date, id) | served by priority, not arrival |
| Completed downloads | `LinkedList` | inserted at the end, traversed in completion order |
| Ratings of an extension | `LinkedList` | inserted and traversed completely |
| Top 10 pages / extensions | `OrderedVector` (fixed size 10) | O(1) maintenance after each visit / rating |
| Transitions between pages | `DirectedGraphImpl`, vertex = URL, edge label = number of transitions | adjacency gives next / previous / suggested pages |

## 3. Implementation summary

- **Visits:** `visitWeb` checks user, tab and page; records the visit in the history, in the per-user
  counter and in the page counter; pushes the page in the tab navigation; refreshes the top 10; and, if the
  tab already had a current page, increments the transition edge `previous -> new`.
- **Rankings:** the `OrderedVector` removes the element and inserts it again with its new rank. Pages are
  ordered by visits and then by URL (ascending); extensions by number of ratings and then by id (ascending).
- **Bookmarks:** `BookmarkTree` holds folders and bookmarks as nodes (root folder `/`). A bookmark with an
  already existing URL replaces the previous one (its data is updated and it moves to the new folder).
- **Ratings:** `rateExtension` checks the extension first and then the user, and rejects a second rating of
  the same user with `DuplicateRatingException`.
- **Downloads:** `Download` is comparable by urgency, size, request date and id; `processDownload` polls the
  queue and appends the download to the completed list.
- **Suggested pages:** pages at distance exactly two, without repetitions and excluding the page itself and its
  direct next pages, in the order found by the traversal.

## 4. Changes and decisions with respect to the official design

1. **Download id is a `String`** (as the tests use), not an integer as in the PEC2 text.
2. **`addBookmarkFolder` creates missing ancestor folders:** `folders.csv` creates `/Travel/Europe` before
   `/Travel` exists, so the strict contract ("parent must exist") cannot be applied. `FolderNotFoundException`
   is still thrown by `addBookmark` and `getBookmarksByFolder`.
3. **Bookmark traversal order:** in each folder its own bookmarks are listed before its subfolders. The PEC2
   text says creation order, but `getAllBookmarksByUserTest` expects this order because folders are loaded
   before bookmarks.
4. **Ratings do not require the extension to be installed** (tests rate without installing). The PEC2
   "rated" flag in the installed list is replaced by a small per-user list of rated extension ids.
5. **Additional classes** (justified by the tests or the design): `BookmarkTree`, `OrderedVector`, and the model
   classes `Folder`, `Tab`, `Download`, `Rating` and `VisitedPage`. The fixed array of users of the PR2 was
   replaced by the `HashTable`.
6. **Transitions** are only recorded by `visitWeb`; `backWeb` and `forwardWeb` do not count.
7. **Pending downloads:** capacity of 100 per user (PEC2: "tens of elements").

## 5. Problems and comments

- The PR3 base redefines `pr2.Browser` (tabs, new extension operations), so the PR2 official code could
  not be reused unchanged and was evolved into the new contract.
- The Javadoc of some operations differs from the PEC2 text or from the test data (points 2 and 3 above);
  the tests and the Javadoc were given priority.
- `pom.xml` validates `checksums.txt` in the `validate` phase, so test files must keep their original content
  and line endings.
- No additional tests were added to the provided set.

## 6. Tests

The provided suites (`BrowserPR2Test`, `BrowserPR3Test`, `BrowserPR3PlusTest`, `BookmarkTreeTest`,
`OrderedVectorTest`, `NavigationHistoryTest`, `DNSResolverTest`, `StackLinkedListTest`,
`OrderedLinkedListTest`, `ArchitectureTest`) pass. Screenshots of the execution are in `evidence/`.