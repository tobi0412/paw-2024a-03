package ar.edu.itba.paw.models.results;

import ar.edu.itba.paw.models.Review;

import java.util.List;

public class ReviewSearchResult {
    private final List<Review> reviews;
    private final int totalCount;
    
    public ReviewSearchResult(List<Review> reviews, int totalCount) {
        this.reviews = reviews;
        this.totalCount = totalCount;
    }
    
    public List<Review> getReviews() {
        return reviews;
    }
    
    public int getTotalCount() {
        return totalCount;
    }
}
