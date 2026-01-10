package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.form.ChefEditFormData;
import ar.edu.itba.paw.webapp.form.ChefRegisterFormData;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.net.URI;
import java.util.Optional;

@Component
@Path("/api/chefs")
public class ChefActionsResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChefActionsResource.class);

    private final ChefService chefService;
    private final NeighborhoodService neighborhoodService;
    private final UserService userService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefActionsResource(ChefService chefService, NeighborhoodService neighborhoodService, UserService userService) {
        this.chefService = chefService;
        this.neighborhoodService = neighborhoodService;
        this.userService = userService;
    }

    @POST
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerChef(@PathParam("chefId") int chefId,
                                 @Valid @BeanParam ChefRegisterFormData formData) throws IOException {
        
        // Get the authenticated user from JWT token
        User user = SecurityUtils.getCurrentUser(userService);
        if (user.getId() != chefId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        }

        if(user.isIsChef()) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"User is already chef\"}")
                    .build();
        }
        
        LOGGER.info("registerChef called for userId: {}", user.getFirstName());

        // Validate neighborhood exists (business validation, not input validation)
        Optional<Neighborhood> neighborhoodOpt = neighborhoodService.getNeighborhood(formData.getNeighborhoodId());
        if (neighborhoodOpt.isEmpty()) {
            LOGGER.warn("Invalid neighborhood ID: {}", formData.getNeighborhoodId());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid neighborhood ID\"}")
                    .build();
        }
        
        // Convert InputStream to MultipartFile if image provided
        MultipartFile imageFile = null;
        if (formData.getImageInputStream() != null) {
            byte[] imageBytes = IOUtils.toByteArray(formData.getImageInputStream());
            if (imageBytes.length > 0) {
                imageFile = new SimpleMultipartFile("image", "chef-image.jpg", "image/jpeg", imageBytes);
            }
        }
        
        // Create chef (includes setting user as chef)
        Chef chef = chefService.registerChefComplete(
                user,
                neighborhoodOpt.get(),
                formData.getAddress(),
                imageFile,
                formData.getDescription(),
                formData.getCash(),
                formData.getTransfer(),
                formData.getCbu()
        );
        
        if (chef != null) {
            URI location = uriInfo.getBaseUriBuilder()
                    .path("api/chefs")  // Corregido: plural "chefs" en lugar de "chef"
                    .path(String.valueOf(chef.getId()))
                    .build();

            ChefDto dto = ChefDto.fromChef(uriInfo, chef);
            
            LOGGER.info("Chef created successfully with ID: {}", chef.getId());
            return Response.created(location).entity(dto).build();
        } else {
            LOGGER.error("Failed to create chef");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to create chef\"}")
                    .build();
        }
    }

    // PUT PARA EDITAR EL CHEF
    @PUT
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response editChef(@PathParam("chefId") int chefId,
                             @Valid @BeanParam ChefEditFormData formData) throws IOException {

        // Get the authenticated chef from JWT token
        Chef chef;
        try {
            chef = SecurityUtils.getCurrentChef(userService, chefService);
        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        } catch (ClassCastException e) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\": \"User is not a chef\"}").build();
        }
        if (chef == null || chefId != chef.getId()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"Chef not found\"}").build();
        }

        // Convertir InputStream a MultipartFile sólo si se envió una nueva imagen
        MultipartFile imageFile = null;
        if (formData.getImageInputStream() != null) {
            byte[] imageBytes = IOUtils.toByteArray(formData.getImageInputStream());
            if (imageBytes.length > 0) {
                imageFile = new SimpleMultipartFile("image", "chef-image.jpg", "image/jpeg", imageBytes);
            }
        }

        Chef edited = chefService.editChef(chef.getId(), formData.getFirstName(), formData.getLastName(), 
                formData.getPhone(), formData.getAddress(), formData.getDescription(),
                formData.getNeighborhoodId(), imageFile, formData.getCash(), formData.getTransfer(), formData.getCbu());
        return Response.ok(ChefDto.fromChef(uriInfo, edited)).build();
    }
}


