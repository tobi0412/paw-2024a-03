package ar.edu.itba.paw.webapp.form;

public class RatingForm {

    private int rating;

    private String comment;

    public int getRating() {
        return rating;
    }

    public String getComment(){
        return comment;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setComment(String comment){
        this.comment = comment;
    }
}
