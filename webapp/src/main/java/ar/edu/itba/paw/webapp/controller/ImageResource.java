package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.webapp.dto.ImageDto;
import ar.edu.itba.paw.webapp.form.ImageUploadFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.net.URI;

@Component
@Path("/api/images")
public class ImageResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageResource.class);
    // Cache por 1 año (imágenes son inmutables una vez creadas)
    private static final int CACHE_MAX_AGE = 31536000; // 365 días

    private final ImageService imageService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ImageResource(ImageService imageService) {
        this.imageService = imageService;
    }

    @GET
    @Path("/{imageId:\\d+}")
    @Produces({ "image/jpeg", "image/png", "image/gif", "image/webp" })
    public Response getImageById(@PathParam("imageId") int imageId, @Context final Request request) throws IOException {
        LOGGER.info("getImageById called with imageId: {}", imageId);

        byte[] imageBytes = imageService.getImage(imageId);

        String etagValue = CacheUtils.generateEtagFromBytes(imageBytes, "|images|" + imageId + "|");
        
        CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

        Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
        if (notModifiedResponse != null) {
            LOGGER.debug("Image {} not modified, returning 304", imageId);
            return Response.fromResponse(notModifiedResponse)
                    .type("image/jpeg")
                    .header("Cache-Control", CacheUtils.createCacheControlHeader(CACHE_MAX_AGE, false))
                    .build();
        }

        LOGGER.debug("Returning image {} with cache headers (conditional + unconditional)", imageId);
        EntityTag etag = new EntityTag(etagValue);
        return Response.ok(imageBytes)
                .type("image/jpeg")
                .tag(etag) 
                .header("Cache-Control", CacheUtils.createCacheControlHeader(CACHE_MAX_AGE, false))
                .build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response postImage(@Valid @BeanParam ImageUploadFormData formData) throws IOException {
        LOGGER.info("postImage called");

        byte[] imageBytes = IOUtils.toByteArray(formData.getImageInputStream());

        int imageId = imageService.uploadImage(imageBytes);

        URI createdUri = uriInfo.getBaseUriBuilder().path("/api/images").path(String.valueOf(imageId)).build();

        ImageDto dto = ImageDto.fromId(uriInfo, imageId);

        return Response.created(createdUri).entity(dto).build();
    }
}
