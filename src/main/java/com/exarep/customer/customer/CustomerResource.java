package com.exarep.customer.customer;

import com.exarep.customer.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

@Path("/api/v1/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Customers", description = "Individuals and businesses")
public class CustomerResource {

    private final CustomerService customerService;

    public CustomerResource(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GET
    @RolesAllowed(Roles.CUSTOMER_READ)
    @Operation(summary = "List customers", description = "Pages through customers ordered by display name.")
    @APIResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CustomerListResponse.class)))
    @APIResponse(responseCode = "400", description = "Invalid type, page or size")
    @APIResponse(responseCode = "401", description = "Not signed in")
    @APIResponse(responseCode = "403", description = "Missing the customer-read role")
    public Response list(
            @Parameter(description = "INDIVIDUAL or BUSINESS; omit for both")
            @QueryParam("type") @Pattern(regexp = "INDIVIDUAL|BUSINESS", message = "{customer.type.invalid}") String type,
            @Parameter(description = "Case-insensitive match on display name")
            @QueryParam("search") String search,
            @Parameter(description = "Zero-based page number")
            @QueryParam("page") @DefaultValue("0") @Min(value = 0, message = "{customer.page.min}") int page,
            @Parameter(description = "Page size, 1 to 100")
            @QueryParam("size") @DefaultValue("20")
            @Min(value = 1, message = "{customer.size.range}") @Max(value = 100, message = "{customer.size.range}") int size) {
        CustomerPage result = customerService.list(
                Optional.ofNullable(type).map(CustomerType::valueOf), Optional.ofNullable(search), page, size);
        return Response.ok(CustomerListResponse.from(result)).build();
    }

    @GET
    @Path("/{customerId}")
    @RolesAllowed(Roles.CUSTOMER_READ)
    @Operation(summary = "Get a customer")
    @APIResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    @APIResponse(responseCode = "401", description = "Not signed in")
    @APIResponse(responseCode = "403", description = "Missing the customer-read role")
    @APIResponse(responseCode = "404", description = "Customer not found")
    public Response get(@PathParam("customerId") Integer customerId) {
        return customerService.findById(customerId)
                .map(customer -> Response.ok(CustomerResponse.from(customer)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @RolesAllowed(Roles.CUSTOMER_WRITE)
    @Operation(summary = "Create an individual or business customer")
    @APIResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    @APIResponse(responseCode = "400", description = "Invalid request")
    @APIResponse(responseCode = "401", description = "Not signed in")
    @APIResponse(responseCode = "403", description = "Missing the customer-write role")
    public Response create(
            @NotNull(message = "{customer.body.required}") @Valid NewCustomerRequest request, @Context UriInfo uriInfo) {
        Customer customer = customerService.create(request.toDomain());
        URI location = uriInfo.getAbsolutePathBuilder().path(customer.customerId().toString()).build();
        return Response.created(location).entity(CustomerResponse.from(customer)).build();
    }

    @PUT
    @Path("/{customerId}")
    @RolesAllowed(Roles.CUSTOMER_WRITE)
    @Operation(summary = "Replace a customer's details", description = "The customer type cannot change.")
    @APIResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    @APIResponse(responseCode = "400", description = "Invalid request")
    @APIResponse(responseCode = "401", description = "Not signed in")
    @APIResponse(responseCode = "403", description = "Missing the customer-write role")
    @APIResponse(responseCode = "404", description = "Customer not found")
    @APIResponse(responseCode = "409", description = "Request would change the customer type")
    public Response update(
            @PathParam("customerId") Integer customerId,
            @NotNull(message = "{customer.body.required}") @Valid EditCustomerRequest request) {
        return customerService.update(request.toDomain(customerId))
                .map(customer -> Response.ok(CustomerResponse.from(customer)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{customerId}")
    @RolesAllowed(Roles.CUSTOMER_WRITE)
    @Operation(summary = "Delete a customer")
    @APIResponse(responseCode = "204", description = "Customer deleted")
    @APIResponse(responseCode = "401", description = "Not signed in")
    @APIResponse(responseCode = "403", description = "Missing the customer-write role")
    @APIResponse(responseCode = "404", description = "Customer not found")
    public Response delete(@PathParam("customerId") Integer customerId) {
        return customerService.delete(customerId)
                ? Response.noContent().build()
                : Response.status(Response.Status.NOT_FOUND).build();
    }

    @ServerExceptionMapper
    public Response mapTypeChange(CustomerTypeChangeException e) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("title", "Customer type cannot change", "detail", e.getMessage()))
                .build();
    }
}
