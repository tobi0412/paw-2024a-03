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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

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
    public Response list(@QueryParam("neighborhoods") List<Integer> neighborhoods,
            @QueryParam("search") String searchText,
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

        int[] neigh = null;

        if (neighborhoods != null && !neighborhoods.isEmpty()) {
            neigh = neighborhoods.stream().mapToInt(Integer::intValue).toArray();
        }

        // Get chefs with pagination (sin filtro de categorías)
        List<Chef> chefs = chefService.getChefs(null, neigh, null, page, size, order, minRating);

        // Si hay búsqueda por texto, filtrar los resultados
        if (searchText != null && !searchText.trim().isEmpty()) {
            String searchLower = searchText.toLowerCase().trim();
            chefs = chefs.stream()
                    .filter(chef -> {
                        String fullName = (chef.getFirstName() + " " + chef.getLastName()).toLowerCase();
                        return fullName.contains(searchLower);
                    })
                    .collect(Collectors.toList());
        }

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

        // Get total count for pagination metadata (sin filtro de categorías)
        long totalElements = chefService.getTotalCount(null, neigh, null, minRating);
        
        // Si hay búsqueda por texto, ajustar el total count
        if (searchText != null && !searchText.trim().isEmpty()) {
            totalElements = chefs.size();
        }
        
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

        // Usar getDishByUserWithoutStatus para mostrar TODOS los platos del chef (incluyendo pausados)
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
        
        // Obtener cantidades por estado usando getCantSales
        // El array ret tiene índices code-1: ret[0]=código1, ret[1]=código2, ret[2]=código3, etc.
        int[] counts = orderService.getCantSales(chef);
        
        // Mapear los códigos del backend a los IDs del frontend
        // Backend códigos: 1=PENDING_CONFIRMATION, 2=REJECTED, 3=PENDING_PAYMENT, 4=PAYMENT_MADE, 5=READY_FOR_PICKUP
        // Frontend IDs: 1=Por confirmar, 2=Pendiente de pago, 3=En preparación, 4=Rechazados, 5=Listo para entrega
        // Mapeo: backend code 1 (ret[0]) -> frontend id 1
        //        backend code 3 (ret[2]) -> frontend id 2
        //        backend code 4 (ret[3]) -> frontend id 3
        //        backend code 2 (ret[1]) -> frontend id 4
        //        backend code 5 (ret[4]) -> frontend id 5
        Map<Integer, Integer> countsMap = new HashMap<>();
        if (counts.length > 0) {
            countsMap.put(1, counts[0]); // PENDING_CONFIRMATION (código 1, índice 0) -> frontend id 1
            countsMap.put(2, counts.length > 2 ? counts[2] : 0); // PENDING_PAYMENT (código 3, índice 2) -> frontend id 2
            countsMap.put(3, counts.length > 3 ? counts[3] : 0); // PAYMENT_MADE (código 4, índice 3) -> frontend id 3
            countsMap.put(4, counts.length > 1 ? counts[1] : 0); // REJECTED (código 2, índice 1) -> frontend id 4
            countsMap.put(5, counts.length > 4 ? counts[4] : 0); // READY_FOR_PICKUP (código 5, índice 4) -> frontend id 5
        } else {
            countsMap.put(1, 0);
            countsMap.put(2, 0);
            countsMap.put(3, 0);
            countsMap.put(4, 0);
            countsMap.put(5, 0);
        }
        
        return Response.ok(countsMap).build();
    }

    // reviews
    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CHEFS_REVIEWS)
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
