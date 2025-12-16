package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.models.Step;
import ar.edu.itba.paw.webapp.dto.StepDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Path("/api/steps")
@Produces(MediaType.APPLICATION_JSON)
public class StepResource {

    private final DishService dishService;

    @Autowired
    public StepResource(DishService dishService) {
        this.dishService = dishService;
    }

    @GET
    public Response list() {
        List<StepDto> steps = dishService.getAllSteps().stream()
                .map(StepDto::from)
                .collect(Collectors.toList());
        return Response.ok(steps).build();
    }

	@GET
	@Path("/{code}")
	public Response getByCode(@PathParam("code") int code) {
		Optional<Step> stepOpt = dishService.getStepByCode(code);
		if (stepOpt.isEmpty()) {
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		StepDto dto = StepDto.from(stepOpt.get());
		return Response.ok(dto).build();
	}
}

