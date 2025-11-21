package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.*;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

    private static final int CACHE_MAX_AGE = 300; // 5 minutos para listas y detalles

    private final ChefService chefService;
    private final OrderService orderService;
    private final UserService userService;
    private final ReviewService reviewService;
    private final NeighborhoodService neighborhoodService;
    private final CategoryService categoryService;
    private final DishService dishService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefResource(ChefService chefService, OrderService orderService, UserService userService,
            ReviewService reviewService, NeighborhoodService neighborhoodService, CategoryService categoryService,
            DishService dishService) {
        this.chefService = chefService;
        this.orderService = orderService;
        this.userService = userService;
        this.reviewService = reviewService;
        this.neighborhoodService = neighborhoodService;
        this.categoryService = categoryService;
        this.dishService = dishService;
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@QueryParam("categories") List<Integer> categories,
            @QueryParam("neighborhoods") List<Integer> neighborhoods,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @QueryParam("order") @DefaultValue("0") int order,
            @QueryParam("minRating") @DefaultValue("0") int minRating,
            @Context Request request) {

        // Validate pagination parameters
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

        int[] cat = null;
        int[] neigh = null;

        if (categories != null && !categories.isEmpty()) {
            cat = categories.stream().mapToInt(Integer::intValue).toArray();
        }
        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neigh = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        // Get chefs with pagination
        List<Chef> chefs = chefService.getChefs(cat, neigh, null, page, size, order, minRating);

        // Cache condicional: generar ETag basado en los chefs
        String etagValue = CacheUtils.buildEtagForList(chefs,
                (c1, c2) -> Integer.compare(c1.getId(), c2.getId()),
                "chefs-page" + page);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        List<ChefDto> dto = chefs.stream().map(c -> {
            ChefDto chefDto = ChefDto.fromChef(uriInfo, c);
            // Count dishes for this chef (only active and not deleted)
            int dishCount = dishService.getDishByUser(c, null).size();
            chefDto.setDishCount(dishCount);
            return chefDto;
        }).collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = chefService.getTotalCount(cat, neigh, null, minRating);
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

        // Build pagination links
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

        // Agregar headers de cache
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

        // Cache condicional: generar ETag basado en el chef
        String etagValue = CacheUtils.buildEtagForObject(chef, "chef-" + id);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        // Crear ChefDto y contar platos
        ChefDto chefDto = ChefDto.fromChef(uriInfo, chef);
        // Count dishes for this chef (only active and not deleted)
        int dishCount = dishService.getDishByUser(chef, null).size();
        chefDto.setDishCount(dishCount);

        // Retornar el chef con headers de cache
        return Response.ok(chefDto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                .build();
    }

    @GET
    @Path("/{chefId}/dishes")
    @Produces(MediaType.APPLICATION_JSON)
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

        List<DishDto> dishes = dishService.getDishByUser(chef, null).stream()
                .map(d -> DishDto.fromDish(uriInfo, d))
                .collect(Collectors.toList());

        return Response.ok(new GenericEntity<List<DishDto>>(dishes) {
        }).build();
    }

    // Sales
    @GET
    @Path("/{chefId}/sales")
    @Produces(MediaType.APPLICATION_JSON)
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

        List<SalesDto> sales = listSales.stream().map(s -> SalesDto.fromSale(uriInfo, s)).collect(Collectors.toList());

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

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<SalesDto>>(sales) {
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

    // reviews
    @GET
    @Path("/{chefId}/reviews")
    @Produces(MediaType.APPLICATION_JSON)
    public Response chefRating(@PathParam("chefId") int chefId,
            @QueryParam("orderBy") @DefaultValue("0") int orderBy,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") final int size,
            @Context Request request) {
        if (page < 1) {
            page = 1;
        }
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Get reviews with pagination
        List<Review> reviews = reviewService.getReviewsByChef(chef, orderBy, page, size);

        // Cache condicional: generar ETag basado en las reviews
        String etagValue = CacheUtils.buildEtagForList(reviews,
                (r1, r2) -> Integer.compare(r1.getReviewId(), r2.getReviewId()),
                "reviews-chef" + chefId + "-page" + page);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        List<ReviewDto> dto = reviews.stream().map(r -> ReviewDto.fromReview(uriInfo, r)).collect(Collectors.toList());

        // Get total count for pagination metadata
        int[] ratingQuantity = reviewService.getRatingQuantity(chef);
        int totalElements = Arrays.stream(ratingQuantity).sum();
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<ReviewDto>>(dto) {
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

        // Agregar headers de cache
        responseBuilder.tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false));

        return responseBuilder.build();
    }
}
