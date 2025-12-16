package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Review;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDateTime;

public class ReviewDto {
    private int rating;
    private String comment;
    private LocalDateTime date;
    private URI chef;
    private URI user;

    public static ReviewDto fromReview(UriInfo uriInfo, Review r) {
        ReviewDto dto = new ReviewDto();
        dto.rating = r.getRating();
        dto.comment = r.getComment();
        dto.date = r.getDate();
        // Note: No self link as there's no endpoint for individual reviews
        // Reviews are accessed via /api/chefs/{chefId}/reviews
        dto.chef = uriInfo.getBaseUriBuilder()
                .path("api/chefs").path(String.valueOf(r.getChef().getId())).build();
        dto.user = uriInfo.getBaseUriBuilder()
                .path("api/users").path(String.valueOf(r.getUser().getId())).build();
        return dto;
    }

    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getDate() { return date; }
    public URI getChef() { return chef; }
    public URI getUser() { return user; }
}


