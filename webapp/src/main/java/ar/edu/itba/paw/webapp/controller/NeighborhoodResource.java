package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.webapp.dto.NeighborhoodDto;
import ar.edu.itba.paw.webapp.utils.CacheUtils;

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

    private static final int CACHE_MAX_AGE = 31536000; // 1 año para neighborhoods (cambian raramente)

    private final NeighborhoodService neighborhoodService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public NeighborhoodResource(NeighborhoodService neighborhoodService) {
        this.neighborhoodService = neighborhoodService;
    }

    @GET
    public Response list(@Context Request request) {
        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
        
        String etagValue = CacheUtils.buildEtagForListUsingIds(neighborhoods,
                Neighborhood::getId,
                "neighborhoods-list");
        
        CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
        if (notModifiedResponse != null) {
            return notModifiedResponse;
        }
        
        List<NeighborhoodDto> dto = neighborhoods.stream()
                .map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n))
                .collect(Collectors.toList());
        
        return CacheUtils.buildCachedResponse(
                Response.ok(new GenericEntity<>(dto) {}),
                etagValue,
                cacheControl
        );
    }


    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id, @Context Request request) {
        return neighborhoodService.getNeighborhood(id)
                .map(n -> {
                    String etagValue = CacheUtils.generateEtagHash("neighborhood-" + id + "-" + n.getId());
                    CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false);
                    
                    // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
                    Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
                    if (notModifiedResponse != null) {
                        return notModifiedResponse;
                    }
                    
                    return CacheUtils.buildCachedResponse(
                            Response.ok(NeighborhoodDto.fromNeighborhood(uriInfo, n)),
                            etagValue,
                            cacheControl
                    );
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


