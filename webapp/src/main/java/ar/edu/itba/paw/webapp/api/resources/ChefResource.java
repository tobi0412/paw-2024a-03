package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.api.dto.ChefDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/chefs")
@Produces(MediaType.APPLICATION_JSON)
public class ChefResource {

    private final ChefService chefService;

    @Autowired
    public ChefResource(ChefService chefService) {
        this.chefService = chefService;
    }

    @GET
    @Path("/")
    public Response list(@QueryParam("categories") List<Integer> categories,
                         @QueryParam("neighborhoods") List<Integer> neighborhoods,
                         @QueryParam("page") @DefaultValue("1") int page,
                         @QueryParam("order") @DefaultValue("0") int order,
                         @QueryParam("minRating") @DefaultValue("0") int minRating) {

        int[] cat = categories != null ? categories.stream().mapToInt(Integer::intValue).toArray() : null;
        int[] neigh = neighborhoods != null ? neighborhoods.stream().mapToInt(Integer::intValue).toArray() : null;

        List<Chef> chefs = chefService.getChefs(cat, neigh, null, page, order, minRating);
        List<ChefDto> dto = chefs.stream().map(ChefDto::fromModel).collect(Collectors.toList());
        return Response.ok(dto).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return chefService.findChefById(id)
                .map(c -> Response.ok(ChefDto.fromModel(c)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


