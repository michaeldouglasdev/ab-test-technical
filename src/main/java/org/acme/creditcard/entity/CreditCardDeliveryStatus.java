package org.acme.creditcard.entity;

import java.time.Instant;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "credit_card_delivery_status")
public class CreditCardDeliveryStatus extends PanacheEntityBase {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  /** Status name set by the transport webhook when the card is delivered. */
  public static final String DELIVERED = "DELIVERED";

  @Column(nullable = false)
  public String name;

  @Column(name = "return_reason")
  public String returnReason;

  @Column(name = "delivery_address")
  public String deliveryAddress;

  @ManyToOne
  @JoinColumn(name = "delivery_id", nullable = false)
  public CreditCardDelivery delivery;

  @Column(name = "created_at", nullable = false, updatable = false)
  public Instant createdAt;

  @PrePersist
  void onPersist() {
    if (createdAt == null) {
      createdAt = Instant.now();
    }
  }
}
