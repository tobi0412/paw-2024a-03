//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.ChefService;
//import ar.edu.itba.paw.interfaces.ReviewService;
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.models.Review;
//import ar.edu.itba.paw.webapp.dto.ReviewDto;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.ws.rs.*;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//import java.util.List;
//import java.util.Optional;
//import java.util.stream.Collectors;
//
//@Component
//@Path("/api/reviews")
//@Produces(MediaType.APPLICATION_JSON)
//public class ReviewResource {
//
//    private final ReviewService reviewService;
//    private final ChefService chefService;
//
//    @Autowired
//    public ReviewResource(ReviewService reviewService, ChefService chefService) {
//        this.reviewService = reviewService;
//        this.chefService = chefService;
//    }
//
//    @GET
//    public Response listByChef(@QueryParam("chefId") int chefId,
//                               @QueryParam("orderBy") @DefaultValue("0") int orderBy,
//                               @QueryParam("page") @DefaultValue("1") int page) {
//        if (chefId <= 0) {
//            return Response.status(Response.Status.BAD_REQUEST).entity("chefId is required").build();
//        }
//        Optional<Chef> chef = chefService.findChefById(chefId);
//        if (!chef.isPresent()) {
//            return Response.status(Response.Status.NOT_FOUND).build();
//        }
//        List<Review> reviews = reviewService.getReviewsByChef(chef.get(), orderBy, page);
//        List<ReviewDto> dto = reviews.stream().map(ReviewDto::fromReview).collect(Collectors.toList());
//        return Response.ok(dto).build();
//    }
//}
//
//
