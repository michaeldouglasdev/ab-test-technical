package org.acme.webhook;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Validates the x-api-key header per webhook endpoint. The provider to validate
 * is taken from {@link WebhookSecured#value()} on the invoked resource method
 * (or class). The API key is resolved from config:
 * {@code webhook.<provider.configKey>.api-key}.
 */
@Provider
@WebhookSecured(WebhookProvider.TRANSPORT)
@Priority(Priorities.AUTHENTICATION)
public class WebhookApiKeyFilter implements ContainerRequestFilter {

  public static final String API_KEY_HEADER = "x-api-key";

  @Inject
  WebhookApiKeyConfig apiKeyConfig;

  @Inject
  ResourceInfo resourceInfo;

  @Override
  public void filter(ContainerRequestContext requestContext) throws IOException {
    WebhookProvider provider = getProviderFromAnnotation();
    if (provider == null) {
      requestContext.abortWith(
          Response.status(Response.Status.INTERNAL_SERVER_ERROR)
              .entity("WebhookSecured must specify provider")
              .build());
      return;
    }

    String expectedKey = apiKeyConfig.getExpectedKey(provider);
    if (expectedKey == null || expectedKey.isBlank()) {
      requestContext.abortWith(
          Response.status(Response.Status.INTERNAL_SERVER_ERROR)
              .entity("Webhook API key not configured for provider: " + provider.getConfigKey())
              .build());
      return;
    }
    expectedKey = expectedKey.trim();

    String apiKey = requestContext.getHeaderString(API_KEY_HEADER);
    if (apiKey == null || apiKey.isBlank() || !expectedKey.equals(apiKey.trim())) {
      requestContext.abortWith(
          Response.status(Response.Status.UNAUTHORIZED)
              .entity("Invalid or missing API Key")
              .build());
    }
  }

  private WebhookProvider getProviderFromAnnotation() {
    Method method = resourceInfo.getResourceMethod();
    if (method != null) {
      WebhookSecured onMethod = method.getAnnotation(WebhookSecured.class);
      if (onMethod != null) {
        return onMethod.value();
      }
    }
    Class<?> resourceClass = resourceInfo.getResourceClass();
    if (resourceClass != null) {
      WebhookSecured onClass = resourceClass.getAnnotation(WebhookSecured.class);
      if (onClass != null) {
        return onClass.value();
      }
    }
    return null;
  }
}
