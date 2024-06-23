package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable=false)
    private int reviewId;

    @Column(nullable=false)
    private int rating;

    @Column(nullable=false)
    private String comment;

    @ManyToOne
    @JoinColumn(name="fk_chef", nullable = false)
    private Chef chef;

    @ManyToOne
    @JoinColumn(name = "fk_user", nullable = false)
    private User user;

    @Column(name="date", nullable = false)
    private LocalDateTime date;

    public Review(){
        // Just for Hibernate
    }

    public Review(int rating, String comment, Chef chef, User user, LocalDateTime date){
        this.rating = rating;
        this.comment = comment;
        this.chef = chef;
        this.user = user;
        this.date = date;
    }

    public int getReviewId() {
        return reviewId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Chef getChef() {
        return chef;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public static class Builder{
        private int reviewId;
        private int rating;
        private String comment;
        private Chef chef;
        private User user;
        private LocalDateTime date;

        public Builder(int rating, String comment, Chef chef, User user, LocalDateTime date){
            this.rating = rating;
            this.comment = comment;
            this.chef = chef;
            this.user = user;
            this.date = date;
        }

        public Builder reviewId(){
            this.reviewId=reviewId;
            return this;
        }

        public Review build(){
            Review review = new Review();
            review.reviewId=reviewId;
            review.rating = rating;
            review.comment = comment;
            review.chef = chef;
            review.user = user;
            review.date = date;
            return review;
        }

    }
}
