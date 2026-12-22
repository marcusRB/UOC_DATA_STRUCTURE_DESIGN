package uoc.ds.pr.model;

public class Comment {
    private String comment;
    private UserProfile userProfile;

    public Comment(String comment, UserProfile userProfile) {
        this.comment = comment;
        this.userProfile = userProfile;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

}