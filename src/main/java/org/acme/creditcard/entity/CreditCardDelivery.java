package org.acme.creditcard.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

@Entity
@Table(name = "credit_card_delivery")
public class CreditCardDelivery extends PanacheEntityBase {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @OneToOne
  @JoinColumn(name = "credit_card_id", nullable = false, unique = true)
  @JsonIgnore
  public CreditCard creditCard;

  @OneToMany(mappedBy = "delivery")
  @JsonIgnore
  public List<CreditCardDeliveryStatus> status;

  @Column(name = "tracking_code", nullable = false)
  public String trackingCode;
}
