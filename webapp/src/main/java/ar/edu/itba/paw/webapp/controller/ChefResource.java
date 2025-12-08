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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

    private static final int CACHE_MAX_AGE = 0;
    private final ChefService chefService;
    private final OrderService orderService;
    private final UserService userService;
    private final DishService dishService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefResource(ChefService chefService, OrderService orderService, UserService userService,
            DishService dishService) {
        this.chefService = chefService;
        this.orderService = orderService;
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

    // Sales
    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_SALES)
    public Response listByUser(@PathParam("chefId") int chefId,
            @QueryParam("status") int status,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null || user.getId() != chefId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }
        // Validate pagination parameters
        if (page < 1) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Page number must be greater than 0")
                    .build();
        }
        List<Order> listSales;
        OrderStatus orderStatus;
        if (status == 1) {
            orderStatus = OrderStatus.PENDING_CONFIRMATION;
        } else if (status == 2) {
            orderStatus = OrderStatus.PENDING_PAYMENT;
        } else if (status == 3) {
            orderStatus = OrderStatus.PAYMENT_MADE;
        } else if (status == 4) {
            orderStatus = OrderStatus.REJECTED;
        } else if (status == 5) {
            orderStatus = OrderStatus.READY_FOR_PICKUP;
        } else if (status == 6) {
            orderStatus = OrderStatus.DELIVERED;
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status not valid")
                    .build();
        }
        // Obtener el Chef del usuario
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Chef not found\"}")
                    .build();
        }

        listSales = orderService.getOrdersFromChefByStatus(chef, orderStatus, page, size);

        List<OrderDto> sales = listSales.stream().map(s -> OrderDto.fromOrder(uriInfo, s)).collect(Collectors.toList());

        // Get total count for pagination metadata - contar solo las ventas del estado
        // específico
        // Primero obtenemos el total de todas las páginas para este estado
        boolean hasNextPage = orderService.nextPage(chef, orderStatus, page, size);
        long totalElements;
        if (hasNextPage) {
            // Si hay más páginas, estimamos el total (aproximado)
            totalElements = (long) page * size + (hasNextPage ? size : listSales.size());
        } else {
            // Si no hay más páginas, el total es exacto
            totalElements = (long) (page - 1) * size + listSales.size();
        }
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size;

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<OrderDto>>(sales) {
        })
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        return responseBuilder.build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_SALES_COUNTS)
    public Response getSalesCounts(@PathParam("chefId") int chefId) {
        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null || user.getId() != chefId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Chef not found\"}")
                    .build();
        }

        int[] counts = orderService.getCantSales(chef);

        Map<Integer, Integer> countsMap = new HashMap<>();
        if (counts.length > 0) {
            countsMap.put(1, counts[0]);
            countsMap.put(2, counts.length > 2 ? counts[2] : 0);
            countsMap.put(3, counts.length > 3 ? counts[3] : 0); // PAYMENT_MADE (código 4, índice 3) -> frontend id 3
            countsMap.put(4, counts.length > 1 ? counts[1] : 0); // REJECTED (código 2, índice 1) -> frontend id 4
            countsMap.put(5, counts.length > 4 ? counts[4] : 0); // READY_FOR_PICKUP (código 5, índice 4) -> frontend id
                                                                 // 5
        } else {
            countsMap.put(1, 0);
            countsMap.put(2, 0);
            countsMap.put(3, 0);
            countsMap.put(4, 0);
            countsMap.put(5, 0);
        }

        return Response.ok(countsMap).build();
    }

}
