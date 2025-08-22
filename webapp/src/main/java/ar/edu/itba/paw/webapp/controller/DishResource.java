package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.webapp.dto.DishDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/dishes")

public class DishResource {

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
            @QueryParam(value = "neighborhood") List<Integer> neighborhood,
            @QueryParam(value = "category") List<Integer> category,
            @QueryParam(value = "orderBy") @DefaultValue("0") int orderBy,
            @QueryParam(value = "minPrice") @DefaultValue("0") String minPrice,
            @QueryParam(value = "maxPrice") @DefaultValue("0") String maxPrice
    ) {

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

        List<Dish> listDishes = dishService.queryBuilder(neighborhoodArray, categoryArray, null, page, minPriceValue, maxPriceValue, orderBy);
        List<DishDto> dishes = listDishes.stream().map(l -> DishDto.fromDish(uriInfo, l)).collect(Collectors.toList());

        UriBuilder base = uriInfo.getBaseUriBuilder();

        //todo: implement pagination links
        return Response.ok(new GenericEntity<List<DishDto>>(dishes) {})
                .link(URI.create(""), "prev").link(URI.create(""), "next")
                .link(URI.create(""), "first").link(URI.create(""), "last")
                .build();
    }

//    @GET
//    @Path("/{id}")
//    public Response getById(@PathParam("id") int id) {
//        return dishService.getDishById(id)
//                .map(d -> Response.ok(DishDto.fromDish(d)).build())
//                .orElse(Response.status(Response.Status.NOT_FOUND).build());
//    }
}