package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Step;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.dto.DishUpdateForm;
import javax.validation.Valid;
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
    private final CategoryService categoryService;

    @Autowired
    public DishResource(DishService dishService, CategoryService categoryService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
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

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        return dishService.getDishById(id)
                .map(d -> Response.ok(DishDto.fromDish(uriInfo, d)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateDish(@PathParam("id") int dishId, @Valid DishUpdateForm updateForm) {
        try {
            // Verify the dish exists
            Dish dish = dishService.getDishById(dishId).orElse(null);
            if (dish == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Dish not found")
                        .build();
            }

            // Validate and get category (use current if not provided)
            Category category = dish.getCategory(); // Default to current category
            if (updateForm.getCategoryId() != null) {
                category = categoryService.getCategory(updateForm.getCategoryId()).orElse(null);
                if (category == null) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("Invalid category ID")
                            .build();
                }
            }
            
            // Validate and get step (use current if not provided)
            Step step = dish.getStep(); // Default to current step
            if (updateForm.getStepId() != null) {
                step = Step.fromCode(updateForm.getStepId());
                if (step == null) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("Invalid step ID. Valid values: 1=ENTRADA, 2=PRINCIPAL, 3=POSTRE")
                            .build();
                }
            }
            
            // Use current values as defaults, update only provided fields
            String name = updateForm.getName() != null ? updateForm.getName() : dish.getName();
            String description = updateForm.getDescription() != null ? updateForm.getDescription() : dish.getDescription();
            Double price = updateForm.getPrice() != null ? updateForm.getPrice() : dish.getPrice();
            Integer stock = updateForm.getStock() != null ? updateForm.getStock() : dish.getStock();
            
            // Update the dish with new or existing values
            dishService.updateDish(
                dishId, 
                name, 
                category, 
                description, 
                stock, 
                price, 
                step, 
                null // Image updates require separate multipart endpoint
            );
            
            // Update availability only if provided
            if (updateForm.getAvailable() != null) {
                dishService.setAvailability(dishId, updateForm.getAvailable());
            }

            // Return the updated dish
            Dish updatedDish = dishService.getDishById(dishId).orElse(null);
            if (updatedDish != null) {
                return Response.ok(DishDto.fromDish(uriInfo, updatedDish)).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("Failed to retrieve updated dish")
                        .build();
            }
        } catch (Exception e) {
            log.error("Error updating dish with ID: " + dishId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Internal server error: " + e.getMessage())
                    .build();
        }
    }
}