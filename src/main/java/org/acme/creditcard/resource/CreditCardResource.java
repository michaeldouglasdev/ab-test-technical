package org.acme.creditcard.resource;

import org.acme.creditcard.dto.CreatePhysicalCreditCardRequest;
import org.acme.creditcard.entity.CreditCard;
import org.acme.creditcard.service.CreditCardService;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/creditcards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreditCardResource {

  private final CreditCardService creditCardService;

  public CreditCardResource(CreditCardService creditCardService) {
    this.creditCardService = creditCardService;
  }

  @GET
  @Path("/{accountId}/physical")
  public Response getPhysicalCard(@PathParam("accountId") Long accountId) {
    CreditCard card = creditCardService.getPhysicalCard(accountId);
    return Response.ok(card).build();
  }

  @Path("/{accountId}/virtual")
  @POST
  public Response createVirtualCreditCard(@PathParam("accountId") Long accountId) {
    CreditCard creditCard = creditCardService.createVirtualCreditCard(accountId);
    return Response.ok(creditCard).build();
  }

  @POST
  @Path("/{accountId}/physical/reissue")
  public Response reissuePhysicalCreditCard(@PathParam("accountId") Long accountId,
      @Valid CreatePhysicalCreditCardRequest request) {
    CreditCard creditCard = creditCardService.reissuePhysicalCreditCard(accountId, request);
    return Response.ok(creditCard).build();
  }

  @POST
  @Path("/{accountId}/physical/{cardId}/validate")
  public Response validatePhysicalCreditCard(@PathParam("accountId") Long accountId,
      @PathParam("cardId") Long cardId) {
    creditCardService.validatePhysicalCreditCard(accountId, cardId);
    return Response.noContent().build();
  }

  @POST
  @Path("/{accountId}/cards/{cardId}/cancel")
  public Response cancelCard(@PathParam("accountId") Long accountId,
      @PathParam("cardId") Long cardId) {
    creditCardService.cancelCard(accountId, cardId);
    return Response.noContent().build();
  }
}
