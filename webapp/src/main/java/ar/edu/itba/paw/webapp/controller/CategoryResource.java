package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.models.Chef;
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
        return Response.ok(categories).build();
    }

    @GET
    @Path("/quantity")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listQuantity() {
        List<CategoryDto> categories = categoryService.getCategoriesAndCant(null)
                .stream().map(c -> CategoryDto.fromCategory(uriInfo, c)).collect(Collectors.toList());
        return Response.ok(categories).build();
    }

    @GET
    @Path("/quantity/{chefId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listQuantityChef(@PathParam("chefId") int chefId) {
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if(chef == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
        }
        List<CategoryDto> categories = categoryService.getCategoriesAndCantFromChef(chef)
                .stream().map(c -> CategoryDto.fromCategory(uriInfo, c)).collect(Collectors.toList());
        return Response.ok(categories).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        return categoryService.getCategory(id)
                .map(c -> Response.ok(CategoryDto.fromCategory(uriInfo, c)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


