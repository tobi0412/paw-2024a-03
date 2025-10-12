package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Review;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDateTime;

public class ReviewDto {
    private int id;
    private int rating;
    private String comment;
    private LocalDateTime date;
    private URI self;
    private URI chef;
    private URI user;

    public static ReviewDto fromReview(UriInfo uriInfo, Review r) {
        ReviewDto dto = new ReviewDto();
        dto.id = r.getReviewId();
        dto.rating = r.getRating();
        dto.comment = r.getComment();
        dto.date = r.getDate();
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/reviews").path(String.valueOf(dto.id)).build();
        dto.chef = uriInfo.getBaseUriBuilder()
                .path("api/chef").path(String.valueOf(r.getChef().getId())).build();
        dto.user = uriInfo.getBaseUriBuilder()
                .path("api/user").path(String.valueOf(r.getUser().getId())).build();
        return dto;
    }

    public int getId() { return id; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getDate() { return date; }
    public URI getSelf() { return self; }
    public URI getChef() { return chef; }
    public URI getUser() { return user; }
}


