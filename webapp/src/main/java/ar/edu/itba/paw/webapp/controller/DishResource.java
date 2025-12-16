package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.interfaces.ValidationService;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.form.*;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Path("/api/dishes")

public class DishResource {

    private static final Logger log = LoggerFactory.getLogger(DishResource.class);
    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    private final DishService dishService;
    private final CategoryService categoryService;
    private final ChefService chefService;
    private final SecurityService securityService;
    private final PaginationService paginationService;
    private final ValidationService validationService;

    @Autowired
    public DishResource(DishService dishService, CategoryService categoryService, ChefService chefService,
            SecurityService securityService, PaginationService paginationService, ValidationService validationService) {
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.chefService = chefService;
        this.securityService = securityService;
        this.paginationService = paginationService;
        this.validationService = validationService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces({
            MediaType.APPLICATION_JSON,
            CustomMediaType.APPLICATION_DISHES_AVAILABLE,
            CustomMediaType.APPLICATION_DISHES_ALL
    })
    public Response listDishes(
            @QueryParam("page") @DefaultValue("1") final int page,
            @QueryParam("size") @DefaultValue("16") final int size,
            @QueryParam(value = "neighborhood") List<Integer> neighborhood,
            @QueryParam(value = "category") List<Integer> category,
            @QueryParam(value = "orderBy") @DefaultValue("0") int orderBy,
            @QueryParam(value = "minPrice") @DefaultValue("0") String minPrice,
            @QueryParam(value = "maxPrice") @DefaultValue("0") String maxPrice,
            @QueryParam(value = "chefId") Integer chefId,
            @QueryParam(value = "search") String searchText,
            @HeaderParam("Accept") String acceptHeader,
            @Context Request request
    ) {
        // Validate pagination parameters
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        // Parse price range
        ValidationService.PriceRange priceRange = validationService.parsePriceRange(minPrice, maxPrice);
        int minPriceValue = priceRange.getMinPrice();
        int maxPriceValue = priceRange.getMaxPrice();

        int [] neighborhoodArray = null;
        int [] categoryArray = null;
        User filterUser = null;
        Chef filterChef = null;

        if(!neighborhood.isEmpty()){
            neighborhoodArray = neighborhood != null ? neighborhood.stream().mapToInt(Integer::intValue).toArray() : new int[0];
        }
        if(!category.isEmpty()){
            categoryArray = category != null ? category.stream().mapToInt(Integer::intValue).toArray() : new int[0];
        }

        if (chefId != null) {
            if (chefId <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Chef ID must be greater than 0\"}")
                        .build();
            }
            filterChef = chefService.findChefById(chefId).orElse(null);
            if (filterChef == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Chef not found\"}")
                        .build();
            }
            filterUser = filterChef;
        }

        // Normalizar searchText (null o vacío se trata como null)
        String normalizedSearchText = validationService.normalizeSearchText(searchText);

        // Determinar si el cliente está pidiendo TODOS los platos del chef (incluyendo deshabilitados)
        boolean wantsAllDishes = acceptHeader != null &&
                acceptHeader.toLowerCase().contains(CustomMediaType.APPLICATION_DISHES_ALL.toLowerCase());

        Chef currentChef = securityService.getCurrentChef().orElse(null);

        List<Dish> listDishes;
        if (wantsAllDishes && filterChef != null && currentChef != null && currentChef.getId() == filterChef.getId()) {
            // ChefPanel: ver todos los platos del propio chef (habilitados y deshabilitados, con o sin stock)
            listDishes = dishService.getDishByUserWithoutStatus(filterChef);
        } else {
            // Vista pública / usuarios: sólo platos disponibles (queryBuilder ya filtra por status/stock)
            listDishes = dishService.queryBuilder(
                    neighborhoodArray,
                    categoryArray,
                    filterUser,
                    page,
                    size,
                    minPriceValue,
                    maxPriceValue,
                    orderBy,
                    normalizedSearchText
            );
        }

        // Cache condicional: generar ETag basado en los platos
        String etagValue = CacheUtils.buildEtagForList(listDishes,
                (d1, d2) -> Integer.compare(d1.getId(), d2.getId()),
                "dishes-page" + page + "-search-" + (normalizedSearchText != null ? normalizedSearchText : "none"));
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            log.debug("Dishes list not modified, returning 304");
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        List<DishDto> dishes = listDishes.stream().map(l -> DishDto.fromDish(uriInfo, l)).collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = dishService.getTotalCount(neighborhoodArray, categoryArray, filterUser, minPriceValue, maxPriceValue, normalizedSearchText);
        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<DishDto>>(dishes) {})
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

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createDish(@FormDataParam("name") String name,
                              @FormDataParam("category") int categoryId,
                              @FormDataParam("description") String description,
                              @FormDataParam("step") int step,
                              @FormDataParam("stock") int stock,
                              @FormDataParam("price") double price,
                              @FormDataParam("image") final InputStream imageInputStream) throws IOException {
        
        // Validate required fields
        if (name == null || name.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Name is required\"}")
                    .build();
        }
        
        if (description == null || description.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Description is required\"}")
                    .build();
        }
        
        // Validate category
        Optional<Category> opCat = categoryService.getCategory(categoryId);
        if (opCat.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid category ID\"}")
                    .build();
        }
        Category cat = opCat.get();

        Chef chef = securityService.getCurrentChef().orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"User not authenticated as chef\"}")
                    .build();
        }
        
        // Validate step
        Optional<Step> stepOpt = dishService.getStepByCode(step);
        if (stepOpt.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid step code\"}")
                    .build();
        }
        Step stepEnum = stepOpt.get();
        
        // Convert InputStream to MultipartFile if image provided
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] bytes = IOUtils.toByteArray(imageInputStream);
            if (bytes.length > 0) {
                imageFile = new SimpleMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }
        
        // Create dish
        Dish dish = dishService.create(
                name,
                cat,
                description,
                stock,
                true,
                price,
                stepEnum,
                imageFile,
                chef
        );
        
        if (dish != null) {
            // Retornar el plato creado sin cache (es un recurso nuevo)
            URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(dish.getId())).build();
            return Response.created(location)
                    .entity(DishDto.fromDish(uriInfo, dish))
                    .build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to create dish\"}")
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id, @Context Request request) {
        Optional<Dish> dishOpt = dishService.getDishById(id);

        if (dishOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Dish dish = dishOpt.get();

        // Cache condicional: generar ETag basado en el plato
        String etagValue = CacheUtils.buildEtagForObject(dish, "dish-" + id);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            log.debug("Dish {} not modified, returning 304", id);
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        // Retornar el plato con headers de cache
        return Response.ok(DishDto.fromDish(uriInfo, dish))
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateDish( @PathParam("id") int dishId,
                                @FormDataParam("name") String name,
                                @FormDataParam("category") int categoryId,
                                @FormDataParam("description") String description,
                                @FormDataParam("stock") int stock,
                                @FormDataParam("price") double price,
                                @FormDataParam("step") int stepId,
                                @FormDataParam("available") boolean available,
                                @FormDataParam("image") final InputStream imageInputStream) throws IOException {
        try {
            // Verify the dish exists
            Dish dish = dishService.getDishById(dishId).orElse(null);
            if (dish == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Dish not found")
                        .build();
            }

            // Validate and get category (required field)
            Category category = categoryService.getCategory(categoryId).orElse(null);
            if (category == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid category ID")
                        .build();
            }
            
            // Validate and get step (required field)
            Optional<Step> stepOpt = dishService.getStepByCode(stepId);
            if (stepOpt.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid step ID. Valid values: 1=ENTRADA, 2=PRINCIPAL, 3=POSTRE")
                        .build();
            }
            Step step = stepOpt.get();

            MultipartFile imageFile = null;
            if (imageInputStream != null) {
                byte[] bytes = IOUtils.toByteArray(imageInputStream);
                if (bytes.length > 0) {
                    imageFile = new SimpleMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
                }
            }

            dishService.updateDish(
                dishId, name, category, description, stock, price, step,imageFile
            );
            
            // Update availability (required field)
            dishService.setAvailability(dishId, available);

            // Return the updated dish
            Dish updatedDish = dishService.getDishById(dishId).orElse(null);
            if (updatedDish != null) {
                return Response.ok(DishDto.fromDish(uriInfo, updatedDish)).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("Failed to retrieve updated dish")
                        .build();
            }
        } catch (Exception e) {
            log.error("Error updating dish with ID: " + dishId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Internal server error: " + e.getMessage())
                    .build();
        }
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchDish(@PathParam("id") int dishId, @Valid @NotNull DishPatchForm patchForm) {
        try {
            // Verify the dish exists
            Dish dish = dishService.getDishById(dishId).orElse(null);
            if (dish == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Dish not found")
                        .build();
            }

            boolean hasStock = patchForm.getStock() != null;
            boolean hasAvailable = patchForm.getAvailable() != null;

            if (!hasStock && !hasAvailable) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("At least one of 'stock' or 'available' must be provided")
                        .build();
            }

            if (hasStock) {
                if (patchForm.getStock() < 0) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("Stock cannot be negative")
                            .build();
                }
                dishService.updateStock(patchForm.getStock(), dishId);
            }

            if (hasAvailable) {
                dishService.setAvailability(dishId, patchForm.getAvailable());
            }

            // Return the updated dish
            Dish updatedDish = dishService.getDishById(dishId).orElse(null);
            if (updatedDish != null) {
                return Response.ok(DishDto.fromDish(uriInfo, updatedDish)).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("Failed to retrieve updated dish")
                        .build();
            }
        } catch (Exception e) {
            log.error("Error updating dish with ID: " + dishId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Internal server error: " + e.getMessage())
                    .build();
        }
    }
}