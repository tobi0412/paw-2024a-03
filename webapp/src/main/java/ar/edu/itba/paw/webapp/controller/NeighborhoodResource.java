package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.dto.NeighborhoodDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/neighborhoods")
@Produces(MediaType.APPLICATION_JSON)
public class NeighborhoodResource {

    private final NeighborhoodService neighborhoodService;
    private final ChefService chefService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public NeighborhoodResource(NeighborhoodService neighborhoodService, ChefService chefService) {
        this.neighborhoodService = neighborhoodService;
        this.chefService = chefService;
    }

    @GET
    public Response list() {
        List<NeighborhoodDto> neighborhoods = neighborhoodService.getNeighborhoods()
                .stream().map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n)).collect(Collectors.toList());
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(neighborhoods) {});
        return r.build();
    }

    @GET
    @Path("/quantity")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listQuantity() {
        List<NeighborhoodDto> neighborhoods = neighborhoodService.getNeighborhoodsAndCant(null)
                .stream().map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n)).collect(Collectors.toList());
        return Response.ok(neighborhoods).build();
    }

    @GET
    @Path("/quantity/{chefId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listQuantityChef(@PathParam("chefId") int chefId) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
        }
        List<NeighborhoodDto> neighborhoods = neighborhoodService.getNeighborhoodsAndCantChef(chef)
                .stream().map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n)).collect(Collectors.toList());
        return Response.ok(neighborhoods).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        return neighborhoodService.getNeighborhood(id)
                .map(n -> Response.ok(NeighborhoodDto.fromNeighborhood(uriInfo, n)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


