package org.acme.creditcard.repository;

import org.acme.creditcard.entity.CreditCardDelivery;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreditCardDeliveryRepository implements PanacheRepository<CreditCardDelivery> {

  public CreditCardDelivery findByTrackingCode(String trackingCode) {
    return find("trackingCode", trackingCode).firstResult();
  }
}
