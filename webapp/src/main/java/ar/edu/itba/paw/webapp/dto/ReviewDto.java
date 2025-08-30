package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Review;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDateTime;

public class ReviewDto {
    private int id;
    private int rating;
    private String comment;
    private int chefId;
    private int userId;
    private LocalDateTime date;
    private URI self;

    public static ReviewDto fromReview(UriInfo uriInfo, Review r) {
        ReviewDto dto = new ReviewDto();
        dto.id = r.getReviewId();
        dto.rating = r.getRating();
        dto.comment = r.getComment();
        dto.chefId = r.getChef() != null ? r.getChef().getId() : 0;
        dto.userId = r.getUser() != null ? r.getUser().getId() : 0;
        dto.date = r.getDate();
        dto.self = uriInfo.getBaseUriBuilder()
                .path("reviews").path(String.valueOf(dto.id)).build();
        return dto;
    }

    public int getId() { return id; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public int getChefId() { return chefId; }
    public int getUserId() { return userId; }
    public LocalDateTime getDate() { return date; }
    public URI getSelf() { return self; }
}


