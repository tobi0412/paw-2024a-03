package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.webapp.dto.DishDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/dishes")

public class DishResource {

    private static final Logger log = LoggerFactory.getLogger(DishResource.class);
    private final DishService dishService;

    @Autowired
    public DishResource(DishService dishService) {
        this.dishService = dishService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listDishes(
            @QueryParam("page") @DefaultValue("1") final int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @QueryParam(value = "neighborhood") List<Integer> neighborhood,
            @QueryParam(value = "category") List<Integer> category,
            @QueryParam(value = "orderBy") @DefaultValue("0") int orderBy,
            @QueryParam(value = "minPrice") @DefaultValue("0") String minPrice,
            @QueryParam(value = "maxPrice") @DefaultValue("0") String maxPrice
    ) {
        // Validate pagination parameters
        log.debug("Hola");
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

        int minPriceValue;
        int maxPriceValue;
        try {
            minPriceValue = Integer.parseInt(minPrice);
        } catch (NumberFormatException e) {
            minPriceValue = 0;
        }
        try {
            maxPriceValue = Integer.parseInt(maxPrice);
        } catch (NumberFormatException e) {
            maxPriceValue = 0;
        }

        int [] neighborhoodArray = null;
        int [] categoryArray = null;

        if(!neighborhood.isEmpty()){
            neighborhoodArray = neighborhood != null ? neighborhood.stream().mapToInt(Integer::intValue).toArray() : new int[0];
        }
        if(!category.isEmpty()){
            categoryArray = category != null ? category.stream().mapToInt(Integer::intValue).toArray() : new int[0];
        }

        // Get dishes with pagination
        List<Dish> listDishes = dishService.queryBuilder(neighborhoodArray, categoryArray, null, page, size, minPriceValue, maxPriceValue, orderBy);
        List<DishDto> dishes = listDishes.stream().map(l -> DishDto.fromDish(uriInfo, l)).collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = dishService.getTotalCount(neighborhoodArray, categoryArray, null, minPriceValue, maxPriceValue);
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<DishDto>>(dishes) {})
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

//    @GET
//    @Path("/{id}")
//    public Response getById(@PathParam("id") int id) {
//        return dishService.getDishById(id)
//                .map(d -> Response.ok(DishDto.fromDish(d)).build())
//                .orElse(Response.status(Response.Status.NOT_FOUND).build());
//    }
}