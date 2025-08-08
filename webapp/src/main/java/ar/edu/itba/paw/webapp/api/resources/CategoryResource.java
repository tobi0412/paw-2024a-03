package ar.edu.itba.paw.webapp.api.resources;

import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.webapp.api.dto.CategoryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryService categoryService;

    @Autowired
    public CategoryResource(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GET
    @Path("/")
    public Response list() {
        List<CategoryDto> categories = categoryService.getCategories()
                .stream().map(CategoryDto::fromModel).collect(Collectors.toList());
        return Response.ok(categories).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {
        return categoryService.getCategory(id)
                .map(c -> Response.ok(CategoryDto.fromModel(c)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}


