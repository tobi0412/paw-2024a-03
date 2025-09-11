package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Step;
import ar.edu.itba.paw.webapp.dto.EnumsDto;
import org.springframework.stereotype.Component;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/steps")
@Produces(MediaType.APPLICATION_JSON)
public class StepResource {

    @GET
    public Response list() {
        List<EnumsDto.StepDto> steps = Arrays.stream(Step.values())
                .filter(s -> s != Step.NULL)
                .map(EnumsDto.StepDto::from)
                .collect(Collectors.toList());
        return Response.ok(steps).build();
    }

	@GET
	@Path("/{code}")
	public Response getByCode(@PathParam("code") int code) {
		Step step = Step.fromCode(code);
		if (step == null || step == Step.NULL) {
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		EnumsDto.StepDto dto = EnumsDto.StepDto.from(step);
		return Response.ok(dto).build();
	}
}

