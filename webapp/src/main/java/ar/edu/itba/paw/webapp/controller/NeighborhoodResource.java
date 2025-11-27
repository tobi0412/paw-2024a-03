package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.NeighborhoodDto;
import ar.edu.itba.paw.webapp.utils.CacheUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/neighborhoods")
@Produces(MediaType.APPLICATION_JSON)
public class NeighborhoodResource {

    private static final int CACHE_MAX_AGE = 3600; // 1 hora para neighborhoods (cambian raramente)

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
    public Response list(@Context Request request) {
        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoods();
        
        // Cache condicional: generar ETag basado en los neighborhoods
        String etagValue = CacheUtils.buildEtagForList(neighborhoods,
                Comparator.comparingInt(Neighborhood::getId),
                "neighborhoods-list");
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                    .build();
        }
        
        List<NeighborhoodDto> dto = neighborhoods.stream()
                .map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n))
                .collect(Collectors.toList());
        
        return Response.ok(new GenericEntity<>(dto) {})
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                .build();
    }

    @GET
    @Produces(CustomMediaType.APPLICATION_NEIGHBORHOODS_QUANTITY)
    public Response listQuantity(@Context Request request) {
        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoodsAndCant(null);
        
        // Cache condicional: generar ETag basado en los neighborhoods
        String etagValue = CacheUtils.buildEtagForList(neighborhoods,
                Comparator.comparingInt(Neighborhood::getId),
                "neighborhoods-quantity");
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                    .build();
        }
        
        List<NeighborhoodDto> dto = neighborhoods.stream()
                .map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n))
                .collect(Collectors.toList());
        
        return Response.ok(dto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                .build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_NEIGHBORHOODS_QUANTITY)
    public Response listQuantityChef(@PathParam("chefId") int chefId, @Context Request request) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
        }
        List<Neighborhood> neighborhoods = neighborhoodService.getNeighborhoodsAndCantChef(chef);
        
        // Cache condicional: generar ETag basado en los neighborhoods del chef
        String etagValue = CacheUtils.buildEtagForList(neighborhoods,
                Comparator.comparingInt(Neighborhood::getId),
                "neighborhoods-chef-" + chefId);
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                    .build();
        }
        
        List<NeighborhoodDto> dto = neighborhoods.stream()
                .map(n -> NeighborhoodDto.fromNeighborhood(uriInfo, n))
                .collect(Collectors.toList());
        
        return Response.ok(dto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                .build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id, @Context Request request) {
        return neighborhoodService.getNeighborhood(id)
                .map(n -> {
                    // Cache condicional: generar ETag basado en el neighborhood
                    String etagValue = CacheUtils.buildEtagForObject(n, "neighborhood-" + id);
                    EntityTag etag = new EntityTag(etagValue);
                    
                    // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
                    Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
                    if (rb != null) {
                        return rb.tag(etag)
                                .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                                .build();
                    }
                    
                    return Response.ok(NeighborhoodDto.fromNeighborhood(uriInfo, n))
                            .tag(etag)
                            .cacheControl(CacheUtils.createCacheControl(0, false, false, true, false))
                            .build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


