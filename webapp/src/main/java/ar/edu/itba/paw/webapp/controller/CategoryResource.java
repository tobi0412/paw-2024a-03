package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.CategoryDto;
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

    private static final int CACHE_MAX_AGE = 3600; // 1 hora para categorías (cambian raramente)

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
    public Response list() {
        System.out.println("Listing categories");
        List<CategoryDto> categories = categoryService.getCategories()
                .stream().map(c -> CategoryDto.fromCategory(uriInfo, c)).collect(Collectors.toList());
        
        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(CACHE_MAX_AGE);
        cacheControl.setPrivate(false);
        
        return Response.ok(categories)
                .cacheControl(cacheControl)
                .build();
    }

    @GET
    @Produces(CustomMediaType.APPLICATION_CATEGORIES_QUANTITY)
    public Response listQuantity() {
        List<CategoryDto> categories = categoryService.getCategoriesAndCant(null)
                .stream().map(c -> CategoryDto.fromCategory(uriInfo, c)).collect(Collectors.toList());
        
        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(CACHE_MAX_AGE);
        cacheControl.setPrivate(false);
        
        return Response.ok(categories)
                .cacheControl(cacheControl)
                .build();
    }

    @GET
    @Path("/{chefId}")
    @Produces(CustomMediaType.APPLICATION_CATEGORIES_QUANTITY)
    public Response listQuantityChef(@PathParam("chefId") int chefId) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
        }
        List<CategoryDto> categories = categoryService.getCategoriesAndCantFromChef(chef)
                .stream().map(c -> CategoryDto.fromCategory(uriInfo, c)).collect(Collectors.toList());
        
        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(CACHE_MAX_AGE);
        cacheControl.setPrivate(false);
        
        return Response.ok(categories)
                .cacheControl(cacheControl)
                .build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(CACHE_MAX_AGE);
        cacheControl.setPrivate(false);
        
        return categoryService.getCategory(id)
                .map(c -> Response.ok(CategoryDto.fromCategory(uriInfo, c))
                        .cacheControl(cacheControl)
                        .build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


