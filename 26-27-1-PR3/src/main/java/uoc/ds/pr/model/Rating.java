package uoc.ds.pr.model;

import uoc.ds.pr.pr2.Browser;

import java.time.LocalDateTime;

public class Rating {
    private final UserProfile userProfile;
    private final Browser.Score score;
    private final String comment;
    private final LocalDateTime date;

    public Rating(UserProfile userProfile, Browser.Score score, String comment, LocalDateTime date) {
        this.userProfile = userProfile;
        this.score = score;
        this.comment = comment;
        this.date = date;
    }

    public UserProfile getUserProfile() { return userProfile; }
    public Browser.Score getScore() { return score; }
    public String getComment() { return comment; }
    public LocalDateTime getDate() { return date; }
}
