package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.*;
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
    private final UserService userService;
    private final DishService dishService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefResource(ChefService chefService, UserService userService,
            DishService dishService) {
        this.chefService = chefService;
        this.userService = userService;
        this.dishService = dishService;
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@QueryParam("neighborhoods") List<Integer> neighborhoods,
            @QueryParam("search") String searchText,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @QueryParam("order") @DefaultValue("0") int order,
            @QueryParam("minRating") @DefaultValue("0") int minRating,
            @Context Request request) {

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

        int[] neigh = null;

        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neigh = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        List<Chef> chefs = chefService.getChefs(null, neigh, null, page, size, order, minRating);

        if (searchText != null && !searchText.trim().isEmpty()) {
            String searchLower = searchText.toLowerCase().trim();
            chefs = chefs.stream()
                    .filter(chef -> {
                        String fullName = (chef.getFirstName() + " " + chef.getLastName()).toLowerCase();
                        return fullName.contains(searchLower);
                    })
                    .collect(Collectors.toList());
        }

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

        long totalElements = chefService.getTotalCount(null, neigh, null, minRating);

        if (searchText != null && !searchText.trim().isEmpty()) {
            totalElements = chefs.size();
        }

        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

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
        User currentUser = SecurityUtils.getCurrentUser(userService);
        if (currentUser == null || currentUser.getId() != chefId) {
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
