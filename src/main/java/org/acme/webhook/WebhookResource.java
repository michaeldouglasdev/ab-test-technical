package org.acme.webhook;

import org.acme.creditcard.dto.CvvRotationWebhookPayload;
import org.acme.creditcard.dto.DeliveryWebhookPayload;
import org.acme.creditcard.service.CreditCardService;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/webhooks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WebhookResource {

  private final CreditCardService creditCardService;

  public WebhookResource(CreditCardService creditCardService) {
    this.creditCardService = creditCardService;
  }

  @POST
  @Path("/card-transport/delivered")
  @WebhookSecured(WebhookProvider.TRANSPORT)
  public Response delivery(@Valid DeliveryWebhookPayload payload) {
    creditCardService.processDeliveryWebhook(payload);
    return Response.ok().build();
  }

  @POST
  @Path("/card-processor/cvv-rotated")
  @WebhookSecured(WebhookProvider.PROCESSOR)
  public Response cvvRotation(@Valid CvvRotationWebhookPayload payload) {
    creditCardService.processCvvRotationWebhook(payload);
    return Response.ok().build();
  }
}
