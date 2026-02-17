package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.models.results.ChefOrdersSearchResult;
import ar.edu.itba.paw.models.results.ChefSearchResult;
import ar.edu.itba.paw.models.results.ChefWithDishCount;
import ar.edu.itba.paw.models.results.ReviewSearchResult;
import ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.ReviewDto;
import ar.edu.itba.paw.webapp.form.ChefListQueryParams;
import ar.edu.itba.paw.webapp.form.ChefOrdersQueryParams;
import ar.edu.itba.paw.webapp.form.ChefReviewsQueryParams;

import ar.edu.itba.paw.webapp.utils.PaginationUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

        private final ChefService chefService;
        private final OrderService orderService;
        private final ReviewService reviewService;
        private final OrderStatisticsService orderStatisticsService;

        @Context
        private UriInfo uriInfo;

        @Autowired
        public ChefResource(ChefService chefService,
                        OrderService orderService,
                        ReviewService reviewService,
                        OrderStatisticsService orderStatisticsService) {
                this.chefService = chefService;
                this.orderService = orderService;
                this.reviewService = reviewService;
                this.orderStatisticsService = orderStatisticsService;
        }

        @GET
        @Path("/")
        @Produces(MediaType.APPLICATION_JSON)
        public Response list(@Valid @BeanParam ChefListQueryParams params,
                        @Context Request request) {

                ChefSearchResult result = chefService.searchChefs(
                                params.getNeighborhoods(),
                                params.getSearchText(),
                                params.getPage(),
                                params.getSize(),
                                params.getOrder(),
                                params.getMinRating());

                List<ChefDto> dto = result.getChefs().stream().map(c -> {
                        ChefDto chefDto = ChefDto.fromChef(uriInfo, c);
                        int dishCount = result.getDishCount(c.getId());
                        chefDto.setDishCount(dishCount);
                        return chefDto;
                }).collect(Collectors.toList());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                dto,
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize());

                return responseBuilder.build();
        }

        @GET
        @Path("/{chefId}")
        @Produces(MediaType.APPLICATION_JSON)
        public Response getById(@PathParam("chefId") int id, @Context Request request) {
                ChefWithDishCount chefWithCount = chefService.findChefByIdWithDishCount(id)
                                .orElseThrow(() -> new ChefNotFoundException(id));

                Chef chef = chefWithCount.getChef();

                ChefDto chefDto = ChefDto.fromChef(uriInfo, chef);
                chefDto.setDishCount(chefWithCount.getDishCount());

                return Response.ok(chefDto).build();
        }

        @GET
        @Path("/{chefId}/reviews")
        @Produces(MediaType.APPLICATION_JSON)
        public Response listChefReviews(@PathParam("chefId") int chefId,
                        @Valid @BeanParam ChefReviewsQueryParams params,
                        @Context Request request) {
                ReviewSearchResult result = reviewService.searchReviewsByChef(
                                chefId,
                                params.getOrderBy(),
                                params.getPage(),
                                params.getSize());

                List<ReviewDto> dto = result.getReviews().stream()
                                .map(r -> ReviewDto.fromReview(uriInfo, r))
                                .collect(Collectors.toList());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                dto,
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize());

                return responseBuilder.build();
        }

        @GET
        @Path("/{chefId}/orders/count")
        @Produces(MediaType.APPLICATION_JSON)
        public Response getChefOrdersCount(@PathParam("chefId") int chefId) {

                Map<String, Integer> countsMap = orderStatisticsService.getChefOrderCounts();

                return Response.ok(countsMap).build();
        }

        @GET
        @Path("/{chefId}/orders")
        @Produces(MediaType.APPLICATION_JSON)
        public Response listChefOrders(@PathParam("chefId") int chefId,
                        @Valid @BeanParam ChefOrdersQueryParams params) {
                ChefOrdersSearchResult result = orderService.searchChefOrders(
                                params.getStatus() != null ? params.getStatus() : "PENDING_CONFIRMATION",
                                params.getPage(),
                                params.getSize());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                result.getOrders().stream()
                                                .map(o -> OrderDto.fromOrder(uriInfo, o))
                                                .collect(Collectors.toList()),
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize(),
                                baseUri -> baseUri.replaceQueryParam("status", params.getStatus()));

                return responseBuilder.build();
        }

}
