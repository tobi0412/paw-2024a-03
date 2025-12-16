package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

    private static final int CACHE_MAX_AGE = 0;
    private final ChefService chefService;
    private final DishService dishService;
    private final SecurityService securityService;
    private final PaginationService paginationService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefResource(ChefService chefService, DishService dishService,
            SecurityService securityService, PaginationService paginationService) {
        this.chefService = chefService;
        this.dishService = dishService;
        this.securityService = securityService;
        this.paginationService = paginationService;
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@QueryParam("neighborhoods") List<Integer> neighborhoods,
            @QueryParam("search") String searchText,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @QueryParam("order") @DefaultValue("-2") int order,
            @QueryParam("minRating") @DefaultValue("0") int minRating,
            @Context Request request) {

        // Validate pagination
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        int[] neigh = null;

        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neigh = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        List<Chef> chefs = chefService.getChefs(searchText, null, neigh, null, page, size, order, minRating);

        String etagValue = CacheUtils.buildEtagForList(chefs,
                (c1, c2) -> Integer.compare(c1.getId(), c2.getId()),
                "chefs-page" + page);
        EntityTag etag = new EntityTag(etagValue);

        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        List<ChefDto> dto = chefs.stream().map(c -> {
            ChefDto chefDto = ChefDto.fromChef(uriInfo, c);
            int dishCount = dishService.getDishByUser(c, null).size();
            chefDto.setDishCount(dishCount);
            return chefDto;
        }).collect(Collectors.toList());

        long totalElements = chefService.getTotalCount(searchText, null, neigh, null, minRating);

        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<ChefDto>>(dto) {
        })
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }
        responseBuilder.tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false));

        return responseBuilder.build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("chefId") int id, @Context Request request) {
        java.util.Optional<Chef> chefOpt = chefService.findChefById(id);

        if (chefOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Chef chef = chefOpt.get();

        String etagValue = CacheUtils.buildEtagForObject(chef, "chef-" + id);
        EntityTag etag = new EntityTag(etagValue);

        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        ChefDto chefDto = ChefDto.fromChef(uriInfo, chef);
        int dishCount = dishService.getDishByUser(chef, null).size();
        chefDto.setDishCount(dishCount);

        return Response.ok(chefDto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                .build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_DISHES)
    public Response getChefDishes(@PathParam("chefId") int chefId) {
        // Check authorization
        if (!securityService.canAccessChefDishes(chefId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"User not authorized\"}")
                    .build();
        }

        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<DishDto> dishes = dishService.getDishByUserWithoutStatus(chef).stream()
                .map(d -> DishDto.fromDish(uriInfo, d))
                .collect(Collectors.toList());

        return Response.ok(new GenericEntity<List<DishDto>>(dishes) {
        }).build();
    }

}
