package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.DishSearchResult;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.DishDto;
import ar.edu.itba.paw.webapp.form.DishCreateFormData;
import ar.edu.itba.paw.webapp.form.DishListQueryParams;
import ar.edu.itba.paw.webapp.form.DishPatchForm;
import ar.edu.itba.paw.webapp.form.DishUpdateFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    private final DishService dishService;
    private final SecurityService securityService;
    private final PaginationService paginationService;

    @Autowired
    public DishResource(DishService dishService,
            SecurityService securityService, PaginationService paginationService) {
        this.dishService = dishService;
        this.securityService = securityService;
        this.paginationService = paginationService;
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

        boolean wantsAllDishes = acceptHeader != null &&
                acceptHeader.toLowerCase().contains(CustomMediaType.APPLICATION_DISHES_ALL.toLowerCase());

        Chef currentChef = securityService.getCurrentChef().orElse(null);

        DishSearchResult result = dishService.searchDishes(
                params.getPage(),
                params.getSize(),
                params.getNeighborhood(),
                params.getCategory(),
                params.getChefId(),
                params.getSearchText(),
                params.getMinPrice(),
                params.getMaxPrice(),
                params.getOrderBy(),
                wantsAllDishes,
                currentChef
        );

        List<DishDto> dishes = result.getDishes().stream()
                .map(d -> DishDto.fromDish(uriInfo, d))
                .collect(Collectors.toList());

        Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                uriInfo,
                dishes,
                result.getTotalCount(),
                params.getPage(),
                params.getSize()
        );

        responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));

        return responseBuilder.build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createDish(@Valid @BeanParam DishCreateFormData formData) throws IOException {
        Chef chef = securityService.getCurrentChef().orElseThrow(() ->
            new IllegalStateException("Chef should be authenticated at this point"));

        Dish dish = dishService.createDish(
                formData.getName(),
                formData.getCategoryId(),
                formData.getDescription(),
                formData.getStep(),
                formData.getStock(),
                formData.getPrice(),
                formData.getImageInputStream(),
                chef
        );

        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(dish.getId())).build();
        return Response.created(location)
                .entity(DishDto.fromDish(uriInfo, dish))
                .build();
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

        return Response.ok(DishDto.fromDish(uriInfo, dish))
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateDish(@PathParam("id") int dishId, @Valid @BeanParam DishUpdateFormData formData) throws IOException {
        Dish updatedDish = dishService.updateDish(
                dishId,
                formData.getName(),
                formData.getCategoryId(),
                formData.getDescription(),
                formData.getStepId(),
                formData.getStock(),
                formData.getPrice(),
                formData.getAvailable(),
                formData.getImageInputStream()
        );

        return Response.ok(DishDto.fromDish(uriInfo, updatedDish)).build();
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchDish(@PathParam("id") int dishId, @Valid @NotNull DishPatchForm patchForm) {
        Dish updatedDish = dishService.patchDish(
                dishId,
                patchForm.getStock(),
                patchForm.getAvailable()
        );

        return Response.ok(DishDto.fromDish(uriInfo, updatedDish)).build();
    }
}