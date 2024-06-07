package ar.edu.itba.paw.models;

import javax.persistence.*;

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

    public Review(){
        // Just for Hibernate
    }

    public Review(int rating, String comment, Chef chef, User user){
        this.rating = rating;
        this.comment = comment;
        this.chef = chef;
        this.user = user;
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
}
