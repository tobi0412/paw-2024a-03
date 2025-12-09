package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.CategoryDto;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/categories")
@Produces(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private static final int CACHE_MAX_AGE = 31536000; // 1 año para categorías (cambian raramente)

    private final CategoryService categoryService;
    private final ChefService chefService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public CategoryResource(CategoryService categoryService, ChefService chefService) {
        this.categoryService = categoryService;
        this.chefService = chefService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@Context Request request) {
        List<Category> categories = categoryService.getCategories();
        
        // Cache condicional: generar ETag basado en las categorías usando IDs directamente
        String etagValue = CacheUtils.buildEtagForListUsingIds(categories,
                Category::getId,
                "categories-list");
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                    .build();
        }
        
        List<CategoryDto> dto = categories.stream()
                .map(c -> CategoryDto.fromCategory(uriInfo, c))
                .collect(Collectors.toList());
        
        return Response.ok(dto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                .build();
    }

    @GET
    @Produces(CustomMediaType.APPLICATION_CATEGORIES_QUANTITY)
    public Response listQuantity(@Context Request request) {
        List<Category> categories = categoryService.getCategoriesAndCant(null);
        
        // Cache condicional: generar ETag basado en las categorías usando IDs directamente
        String etagValue = CacheUtils.buildEtagForListUsingIds(categories,
                Category::getId,
                "categories-quantity");
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                    .build();
        }
        
        List<CategoryDto> dto = categories.stream()
                .map(c -> CategoryDto.fromCategory(uriInfo, c))
                .collect(Collectors.toList());
        
        return Response.ok(dto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                .build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CATEGORIES_QUANTITY)
    public Response listQuantityChef(@PathParam("chefId") int chefId, @Context Request request) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
        }
        List<Category> categories = categoryService.getCategoriesAndCantFromChef(chef);
        
        // Cache condicional: generar ETag basado en las categorías del chef usando IDs directamente
        String etagValue = CacheUtils.buildEtagForListUsingIds(categories,
                Category::getId,
                "categories-chef-" + chefId);
        EntityTag etag = new EntityTag(etagValue);
        
        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                    .build();
        }
        
        List<CategoryDto> dto = categories.stream()
                .map(c -> CategoryDto.fromCategory(uriInfo, c))
                .collect(Collectors.toList());
        
        return Response.ok(dto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                .build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id, @Context Request request) {
        return categoryService.getCategory(id)
                .map(c -> {
                    // Cache condicional: generar ETag basado en el ID de la categoría
                    String etagValue = CacheUtils.generateEtagHash("category-" + id + "-" + c.getId());
                    EntityTag etag = new EntityTag(etagValue);
                    
                    // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
                    Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
                    if (rb != null) {
                        return rb.tag(etag)
                                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                                .build();
                    }
                    
                    return Response.ok(CategoryDto.fromCategory(uriInfo, c))
                            .tag(etag)
                            .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, false, false))
                            .build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


