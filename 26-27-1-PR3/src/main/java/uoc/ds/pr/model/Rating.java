package uoc.ds.pr.model;

import uoc.ds.pr.pr2.Browser;

public class Rating {
    private UserProfile userProfile;
    private Browser.Score score;
    private String comment;

    public UserProfile getUserProfile() { return userProfile; }
    public Browser.Score getScore() { return score; }
    public String getComment() { return comment; }
}
