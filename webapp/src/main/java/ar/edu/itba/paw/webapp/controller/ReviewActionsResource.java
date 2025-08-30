//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.ChefService;
//import ar.edu.itba.paw.interfaces.ReviewService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.models.Review;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.dto.ReviewDto;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//
//import javax.ws.rs.*;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//import java.time.LocalDateTime;
//
//@Component
//@Path("/api/reviews")
//public class ReviewActionsResource {
//
//    public static class CreateReviewRequest { public int chefId; public int rating; public String comment; }
//
//    private final ReviewService reviewService;
//    private final ChefService chefService;
//    private final UserService userService;
//
//    @Autowired
//    public ReviewActionsResource(ReviewService reviewService, ChefService chefService, UserService userService) {
//        this.reviewService = reviewService;
//        this.chefService = chefService;
//        this.userService = userService;
//    }
//
//    @POST
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response create(CreateReviewRequest req) {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//        User user = userService.findByMail(auth.getName()).orElse(null);
//        if (user == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//        Chef chef = chefService.findChefById(req.chefId).orElse(null);
//        if (chef == null) return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
//
//        Review review = reviewService.create(req.rating, req.comment, chef, user, LocalDateTime.now());
//        return Response.status(Response.Status.CREATED).entity(ReviewDto.fromReview(review)).build();
//    }
//}
//
//
