package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.webapp.api.dto.NeighborhoodDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/neighborhoods")
@Produces(MediaType.APPLICATION_JSON)
public class NeighborhoodResource {

    private final NeighborhoodService neighborhoodService;

    @Autowired
    public NeighborhoodResource(NeighborhoodService neighborhoodService) {
        this.neighborhoodService = neighborhoodService;
    }

    @GET
    @Path("/")
    public Response list() {
        List<NeighborhoodDto> neighborhoods = neighborhoodService.getNeighborhoods()
                .stream().map(NeighborhoodDto::fromModel).collect(Collectors.toList());
        return Response.ok(neighborhoods).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return neighborhoodService.getNeighborhood(id)
                .map(n -> Response.ok(NeighborhoodDto.fromModel(n)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


