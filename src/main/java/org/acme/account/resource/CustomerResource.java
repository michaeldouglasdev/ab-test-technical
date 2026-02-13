package org.acme.account.resource;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.acme.account.dto.CreateCustomerRequest;
import org.acme.account.dto.CustomerResponse;
import org.acme.account.entity.Customer;
import org.acme.account.service.CustomerService;
import org.acme.account.service.CustomerService.CreateCustomerResponse;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    private final CustomerService customerService;

    public CustomerResource(CustomerService customerService) {
        this.customerService = customerService;
    }

    @POST
    public Response createCustomer(@Valid CreateCustomerRequest request) {
        CreateCustomerResponse result = customerService.createCustomer(request);
        return Response.status(Response.Status.CREATED).entity(result).build();
    }

    @GET
    @Path("/{id}")
    @Transactional(Transactional.TxType.REQUIRED)
    public Response getCustomer(@PathParam("id") Long id) {
        Customer customer = customerService.findById(id);
        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(CustomerResponse.from(customer)).build();
    }
}
