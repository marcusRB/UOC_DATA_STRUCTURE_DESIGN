# Web Browser Simulator

An academic project for the course *Diseño de Estructuras de Datos* (UOC, 2026-1, PR2).
It implements a browser simulator with user profiles, browsing history and navigation,
bookmarks, configuration options, and extensions, built on the official PEC1 design and
the `DSLib` data-structure library (no `java.util` collections).

- **Name:** _MARCO RUSSO_
- **E-mail:** _mrussorb@uoc.edu_

## Features

- Create and update user profiles.
- Save bookmarks and configuration options for each profile.
- Register extensions, associate them with profiles, and add comments.
- Visit pages with a date and time, maintain browsing history, and retrieve the
  most visited pages (per user and global).
- Navigate backward and forward through each profile's browsing history.
- Resolve domain names using a configurable local DNS table.

## Scope of the delivery

All operations of the `Browser` and `BrowserHelper` interfaces are implemented in
`BrowserPR2Impl`, together with the model, the exceptions (all extend `DSException`) and
the data structures that DSLib does not provide. Interfaces and provided tests were not
modified; `mvn verify` reports every checksum as `OK`.

## Project structure

- `src/main/java/uoc/ds/pr/pr2`: the `Browser` and `BrowserHelper` interfaces,
  their implementation (`BrowserPR2Impl`), and navigation management (`NavigationHistory`).
- `src/main/java/uoc/ds/pr/model`: models for profiles, pages, history,
  bookmarks, extensions, comments, configuration options, and DNS entries.
- `src/main/java/uoc/ds/pr/util`: custom data structures (`StackLinkedList`,
  `OrderedLinkedList`) and DNS resolution (`DNSResolver`).
- `src/main/java/uoc/ds/pr/exceptions`: domain-specific exceptions.
- `src/test/java` and `src/test/resources`: automated tests and test CSV data.

> **Important:** Modifying the tests provided with this project is strictly
> prohibited.

The main interface is `uoc.ds.pr.pr2.Browser`, implemented by
`BrowserPR2Impl`. The `getHelper()` method provides helper operations for
querying data and adding DNS entries. A page's domain must be registered in the
DNS table before the page can be visited.

## Requirements used

- openjdk version "21.0.2" 2024-01-16
-  OpenJDK Runtime Environment (build 21.0.2+13-58)
-  OpenJDK 64-Bit Server VM (build 21.0.2+13-58, mixed mode, sharing)
- Apache Maven.

The project uses the `DSLib` library included in `lib/DSLib-2.1-8.jar` and declares its
testing and CSV dependencies in `pom.xml`.

## How to run

```bash
mvn clean verify                          # all tests + checksum validation of src/test
mvn test -Dtest=BrowserPR2Test            # one test class
mvn test -Dtest=BrowserPR2ExtraTest       # the additional tests of this delivery
```

## Design: the official PEC1 solution, structure by structure

| Element | Structure | Reason (PEC1 volumes) |
|---|---|---|
| User profiles | static vector `UserProfile[MAX_USERS_ACCOUNTS]` + counter | known size, tens |
| History of a user | `OrderedLinkedList<HistoryWebPage>` (extends `LinkedList`) | unknown size, hundreds, sorted by date |
| Bookmarks, extensions, comments | `LinkedList` | unknown size |
| Configuration options | static vector `ConfigurationOption[MAX_CONFIGURATIONS]` | known size, hundreds |
| Back / forward | `NavigationHistory`: two `StackLinkedList` + current page, per user | LIFO, unknown size |
| Most visited page (user, global) | pointer to a `WebPage` + counter | O(1) query |

**Costs** (U users, UH history entries, UM bookmarks, UC options, E extensions, D DNS entries):
`addUserProfile` O(U) · `addBookmark` O(U+UM) · `editConfigurationOption` O(U+UC) ·
`addExtension` O(U+E) · `addCommentToExtension` O(E+U) · `visitWeb` O(U+D+UH+U·UH) ·
`backWeb` / `forwardWeb` O(U) · `getMostVisitedWeb` O(1) · `getMostVisitedWebByUser` O(U) ·
`getHistoryWebsByUser` / `getAllBookmarksByUser` O(U).

**Most visited pages.** Visits are counted by traversing the history, as the PEC1 solution
assumes. After each visit only the visited URL can overtake the current maximum, so one
recount per user (or one sum over all users for the global page) is enough. On a tie, the
page that reached the maximum first is kept.

## Additions and changes over the PEC1 design (with justification)

1. **`DNSResolver` and `DNSEntry`.** `visitWeb` must throw `DNSResolverException` when the
   host of the URL is not registered, and PEC1 had no DNS concept. The table is a
   `LinkedList` (sequential structures only); host extraction is manual, without `java.net`.
  - *Entries are not deduplicated by host.* The first version replaced an entry when its
    host already existed, and `BrowserPR2Test.setUp` failed with `Expected: 13, Actual: 12`
    because it expects every row loaded from `dns_entries.csv` to be counted. The table now
    keeps every entry that is added and resolves a host with its first match.
2. **Global `LinkedList<Extension>`.** `addCommentToExtension` and `getExtension` receive only
   the extension id, so a global lookup is needed. User lists share the same objects.
3. **`OrderedLinkedList`.** Not in DSLib (course forum, 5 Nov): it extends `LinkedList` and
   adds `insertOrdered`. Insertion is O(1) when the visit is not older than the last one
   (the usual case) and O(n) otherwise. `HistoryWebPage` is `Comparable` by access date.
4. **Visit counter in `WebPage`** (`getVisits`, needed by `BrowserPR2Test`). Only the pages
   returned by the most-visited queries carry it: the user's total for
   `getMostVisitedWebByUser`, the total over all users for `getMostVisitedWeb`.
5. **`NavigationHistory`** (needed by `NavigationHistoryTest`). It isolates the back/forward
   logic of PEC1 section 2.b in its own class, used by `UserProfile`.
6. `UserProfile` also keeps its most recent history entry, so `getLastVisitedWeb` is O(1).

## Decisions on ambiguous points

- `addExtension`: an unknown id creates the extension, a known id updates it.
  `ExtensionNotFoundException` stays declared in the signature (a confirmed erratum) but is
  never thrown.
- `backWeb` / `forwardWeb` return `null` when there is no page to go to.
- Visiting a new page discards the forward stack, as `NavigationHistoryTest` requires.
- Overflow of the static vectors throws `IllegalStateException`, since the interface
  defines no exception for it.

## Tests

The provided tests are untouched (`ArchitectureTest`, `BrowserPR2Test`, `NavigationHistoryTest`,
`DNSResolverTest`, `StackLinkedListTest`).

New tests are in `src/test/java/uoc/ds/pr/BrowserPR2ExtraTest.java` (JUnit 5, own data, no
dependency on `FactoryBrowser`):

| Test | What it covers |
|---|---|
| `addUserProfileUpdatesExistingId` | an existing id updates the profile, the counter does not grow |
| `bookmarkInsertUpdateAndErrors` | insert, update by URL, both exceptions, isolation between users |
| `configurationInsertAndUpdate` | insert, update by id, unknown user |
| `extensionsAndComments` | update of an existing extension, comments, both exceptions |
| `visitRequiresUserAndDns` | unknown user, unknown host, empty history |
| `historyKeepsVisitOrder` | chronological order and last visited page |
| `historyIsSortedByDateEvenIfVisitsArriveOutOfOrder` | ordered insertion in `OrderedLinkedList` |
| `backForwardSequenceOfPec1` | A, B, back, C, back, forward, and limit cases |
| `mostVisitedByUserAndGlobal` | per-user and global most visited page |
| `stackLinkedListIsLifo` | LIFO order and empty-stack error |

The new file is not listed in `checksums.txt`; no provided file was changed.

## Evidence

- Checksum validation
![](screenshot_checksum.png)


- java test validation
![](screenshot_javatest.png)