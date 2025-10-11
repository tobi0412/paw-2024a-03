package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.dto.*;
import ar.edu.itba.paw.webapp.form.ChefForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Path("/api/chef")
public class ChefResource {

    private final ChefService chefService;
    private final OrderService orderService;
    private final UserService userService;
    private final ReviewService reviewService;
    private final NeighborhoodService neighborhoodService;
    private final CategoryService categoryService;

    @Context
    private UriInfo uriInfo;


    @Autowired
    public ChefResource(ChefService chefService, OrderService orderService, UserService userService, ReviewService reviewService, NeighborhoodService neighborhoodService, CategoryService categoryService) {
        this.chefService = chefService;
        this.orderService = orderService;
        this.userService = userService;
        this.reviewService = reviewService;
        this.neighborhoodService = neighborhoodService;
        this.categoryService = categoryService;
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@QueryParam("categories") List<Integer> categories,
                         @QueryParam("neighborhoods") List<Integer> neighborhoods,
                         @QueryParam("page") @DefaultValue("1") int page,
                         @QueryParam("size") @DefaultValue("16") final int size,
                         @QueryParam("order") @DefaultValue("0") int order,
                         @QueryParam("minRating") @DefaultValue("0") int minRating) {

        // Validate pagination parameters
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }
        
        if (size < 1 || size > 100) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page size must be between 1 and 100")
                    .build();
        }

        int[] cat = null;
        int[] neigh = null;

        if(categories != null && !categories.isEmpty()){
            cat = categories.stream().mapToInt(Integer::intValue).toArray();
        }
        if(neighborhoods != null && !neighborhoods.isEmpty()){
            neigh = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        // Get chefs with pagination
        List<Chef> chefs = chefService.getChefs(cat, neigh, null, page, size, order, minRating);
        List<ChefDto> dto = chefs.stream().map(c -> ChefDto.fromChef(uriInfo, c)).collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = chefService.getTotalCount(cat, neigh, null, minRating);
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<ChefDto>>(dto) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }
// no funca
//    @POST
//    @Path("/{userId}")
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response createChef(@PathParam("userId") int userId,@Valid ChefForm chefForm) throws IOException {
//        if(chefForm == null){
//            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid chef data").build();
//        }
//        Optional<User> optionalUser = userService.findById(userId);
//        if(optionalUser.isEmpty()){
//            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid userId").build();
//        }
//        Optional<Neighborhood> optionalNeighborhood = neighborhoodService.getNeighborhood(chefForm.getFkNeighborhood());
//        if(optionalNeighborhood.isEmpty()){
//            System.out.println("Neighborhood not found: " + chefForm.getFkNeighborhood());
//            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid neighborhood").build();
//        }
//        User user = optionalUser.get();
//        Neighborhood neighborhood = optionalNeighborhood.get();
//        Chef chef = chefService.registerChef(
//                user,
//                neighborhood,
//                chefForm.getAddress(),
//                chefForm.getImage(),
//                chefForm.getDescription(),
//                chefForm.isCash(),
//                chefForm.isTransfer(),
//                chefForm.getCbu());
//
//        if (chef != null) {
//            // URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(chef.getId())).build();
//            // return Response.created(location).build();
//            URI location = uriInfo.getAbsolutePathBuilder().build();
//
//            // Create a simple response object with the chef ID and location
//            String responseBody = String.format("{\"id\": %d, \"location\": \"%s\"}",
//                    chef.getId(), location.toString());
//
//            return Response.created(location)
//                    .entity(responseBody)
//                    .build();
//        } else {
//            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Failed to create chef").build();
//        }
//    }

    //todo revisar tobi
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        return chefService.findChefById(id)
                .map(c -> Response.ok(ChefDto.fromChef(uriInfo, c)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }


    //Sales
    @GET
    @Path("/{userId}/sales")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listByUser(@PathParam("userId") int userId,
                               @QueryParam("status") int status,
                               @QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("size") @DefaultValue("16") final int size
                               ){
        //todo ver cómo obtenemos el userId
        if (userId <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("userId is required").build();
        }
        User user = userService.findById(userId).orElse(null);
        // Validate pagination parameters
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }
        List<Order> listSales;
        // todo Por ahora devolvemos ventas del usuario; la obtención de User real se hará en auth
        if(status == 1)
            listSales = orderService.getOrdersFromChefByStatus((Chef) user, 1, page, size);
        else if(status == 2) {
            listSales = orderService.getOrdersFromChefByStatus((Chef) user,4,page, size);
        }
        else if(status == 3) {
            listSales = orderService.getOrdersFromChefByStatus((Chef) user,5,page, size);
        }
        else if(status == 4) {
            listSales = orderService.getOrdersFromChefByStatus((Chef) user,3,page, size);
        }else if(status == 5) {
            listSales = orderService.getOrdersFromChefByStatus((Chef) user,6,page, size);
        }
        else{
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status not valid")
                    .build();
        }

        List<SalesDto> sales = listSales.stream().map(s -> SalesDto.fromSale(uriInfo, s)).collect(Collectors.toList());

        //Get total count for pagination metadata
        long totalElements = orderService.getTotalSalesCount((Chef) user);
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<SalesDto>>(sales) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }

    //reviews
    @GET
    @Path("{chefId}/reviews")
    @Produces(MediaType.APPLICATION_JSON)
    public Response chefRating(@PathParam("chefId") int chefId,
                               @QueryParam("orderBy") @DefaultValue("0") int orderBy,
                               @QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("size") @DefaultValue("10") final int size
    ){
        if(page < 1){
            page = 1;
        }
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Get reviews with pagination
        List<Review> reviews = reviewService.getReviewsByChef(chef, orderBy,page, size);
        List<ReviewDto> dto = reviews.stream().map(r -> ReviewDto.fromReview(uriInfo, r)).collect(Collectors.toList());

        // Get total count for pagination metadata
        int[] ratingQuantity = reviewService.getRatingQuantity(chef);
        int totalElements = Arrays.stream(ratingQuantity).sum();
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();


        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<ReviewDto>>(dto) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }
}


