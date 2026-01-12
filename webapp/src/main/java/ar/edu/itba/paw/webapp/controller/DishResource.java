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
import ar.edu.itba.paw.webapp.form.DishCreateFormData;
import ar.edu.itba.paw.webapp.form.DishListQueryParams;
import ar.edu.itba.paw.webapp.form.DishPatchForm;
import ar.edu.itba.paw.webapp.form.DishUpdateFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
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
    public Response listDishes(@Valid @BeanParam DishListQueryParams params,
                              @HeaderParam("Accept") String acceptHeader,
                              @Context Request request) {
        // Validate pagination parameters
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(params.getPage(), params.getSize());
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        // Parse price range
        ValidationService.PriceRange priceRange = validationService.parsePriceRange(params.getMinPrice(), params.getMaxPrice());
        int minPriceValue = priceRange.getMinPrice();
        int maxPriceValue = priceRange.getMaxPrice();

        int [] neighborhoodArray = null;
        int [] categoryArray = null;
        User filterUser = null;
        Chef filterChef = null;

        if(params.getNeighborhood() != null && !params.getNeighborhood().isEmpty()){
            neighborhoodArray = params.getNeighborhood().stream().mapToInt(Integer::intValue).toArray();
        }
        if(params.getCategory() != null && !params.getCategory().isEmpty()){
            categoryArray = params.getCategory().stream().mapToInt(Integer::intValue).toArray();
        }

        if (params.getChefId() != null) {
            filterChef = chefService.findChefById(params.getChefId()).orElse(null);
            if (filterChef == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Chef not found\"}")
                        .build();
            }
            filterUser = filterChef;
        }

        // Normalizar searchText (null o vacío se trata como null)
        String normalizedSearchText = validationService.normalizeSearchText(params.getSearchText());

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
                    params.getPage(),
                    params.getSize(),
                    minPriceValue,
                    maxPriceValue,
                    params.getOrderBy(),
                    normalizedSearchText
            );
        }

        List<DishDto> dishes = listDishes.stream().map(l -> DishDto.fromDish(uriInfo, l)).collect(Collectors.toList());

        // Get total count for pagination metadata
        long totalElements = dishService.getTotalCount(neighborhoodArray, categoryArray, filterUser, minPriceValue, maxPriceValue, normalizedSearchText);
        long totalPages = paginationService.calculateTotalPages(totalElements, params.getSize());

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<DishDto>>(dishes) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", params.getPage())
                .header("X-Page-Size", params.getSize())
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");

        // Add previous page link if not on first page
        if (params.getPage() > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", params.getPage() - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }

        // Add next page link if not on last page
        if (params.getPage() < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", params.getPage() + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }

        // Desactivar completamente la cache del lado del cliente para la lista de platos
        responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));

        return responseBuilder.build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    // Autorización delegada a Spring Security en WebAuthConfig (requiere ROLE_CHEF)
    public Response createDish(@Valid @BeanParam DishCreateFormData formData) throws IOException {
        // Validate category exists (business validation, not input validation)
        Optional<Category> opCat = categoryService.getCategory(formData.getCategoryId());
        if (opCat.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid category ID\"}")
                    .build();
        }
        Category cat = opCat.get();

        // Obtener chef autenticado (ya validado por Spring Security)
        Chef chef = securityService.getCurrentChef().orElseThrow(() -> 
            new IllegalStateException("Chef should be authenticated at this point"));
        
        // Validate step exists (business validation, not input validation)
        Optional<Step> stepOpt = dishService.getStepByCode(formData.getStep());
        if (stepOpt.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid step code\"}")
                    .build();
        }
        Step stepEnum = stepOpt.get();
        
        // Convert InputStream to MultipartFile if image provided
        MultipartFile imageFile = null;
        if (formData.getImageInputStream() != null) {
            byte[] bytes = IOUtils.toByteArray(formData.getImageInputStream());
            if (bytes.length > 0) {
                imageFile = new SimpleMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
            }
        }
        
        // Create dish
        Dish dish = dishService.create(
                formData.getName(),
                cat,
                formData.getDescription(),
                formData.getStock(),
                true,
                formData.getPrice(),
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

        // Retornar el plato deshabilitando completamente la cache en el cliente
        return Response.ok(DishDto.fromDish(uriInfo, dish))
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateDish(@PathParam("id") int dishId, @Valid @BeanParam DishUpdateFormData formData) throws IOException {
        try {
            // Verify the dish exists
            Dish dish = dishService.getDishById(dishId).orElse(null);
            if (dish == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Dish not found")
                        .build();
            }

            // Validate and get category exists (business validation, not input validation)
            Category category = categoryService.getCategory(formData.getCategoryId()).orElse(null);
            if (category == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid category ID")
                        .build();
            }
            
            // Validate and get step exists (business validation, not input validation)
            Optional<Step> stepOpt = dishService.getStepByCode(formData.getStepId());
            if (stepOpt.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid step ID. Valid values: 1=ENTRADA, 2=PRINCIPAL, 3=POSTRE")
                        .build();
            }
            Step step = stepOpt.get();

            MultipartFile imageFile = null;
            if (formData.getImageInputStream() != null) {
                byte[] bytes = IOUtils.toByteArray(formData.getImageInputStream());
                if (bytes.length > 0) {
                    imageFile = new SimpleMultipartFile("file", "dish-image.jpg", "image/jpeg", bytes);
                }
            }

            dishService.updateDish(
                dishId, formData.getName(), category, formData.getDescription(), 
                formData.getStock(), formData.getPrice(), step, imageFile
            );
            
            // Update availability (required field)
            dishService.setAvailability(dishId, formData.getAvailable());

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

            if (hasStock) {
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