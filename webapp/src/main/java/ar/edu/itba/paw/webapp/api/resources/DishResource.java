package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.webapp.api.dto.DishDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/dishes")
@Produces(MediaType.APPLICATION_JSON)
public class DishResource {

    private final DishService dishService;

    @Autowired
    public DishResource(DishService dishService) {
        this.dishService = dishService;
    }

    @GET
    @Path("/")
    public Response listTopDishes(@QueryParam("limit") @DefaultValue("8") int limit) {
        List<Dish> dishes = dishService.getTopDishes(limit);
        List<DishDto> dto = dishes.stream().map(DishDto::fromModel).collect(Collectors.toList());
        return Response.ok(dto).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return dishService.getDishById(id)
                .map(d -> Response.ok(DishDto.fromModel(d)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


