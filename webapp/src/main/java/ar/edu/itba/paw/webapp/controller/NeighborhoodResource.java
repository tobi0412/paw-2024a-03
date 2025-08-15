package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.webapp.dto.NeighborhoodDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/neighborhoods")
@Produces(MediaType.APPLICATION_JSON)
public class NeighborhoodResource {

    private static final Logger log = LoggerFactory.getLogger(NeighborhoodResource.class);
    private final NeighborhoodService neighborhoodService;

    @Autowired
    public NeighborhoodResource(NeighborhoodService neighborhoodService) {
        this.neighborhoodService = neighborhoodService;
    }

    @GET
    public Response list() {
        List<NeighborhoodDto> neighborhoods = neighborhoodService.getNeighborhoods()
                .stream().map(NeighborhoodDto::fromModel).collect(Collectors.toList());
        log.debug("barrios: "+neighborhoods.toString());
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(neighborhoods) {});
        return r.build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return neighborhoodService.getNeighborhood(id)
                .map(n -> Response.ok(NeighborhoodDto.fromModel(n)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


