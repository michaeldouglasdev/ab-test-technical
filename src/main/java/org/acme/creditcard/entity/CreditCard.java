package org.acme.creditcard.entity;

import java.time.Instant;

import org.acme.account.entity.Account;
import org.acme.account.entity.Customer;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "credit_card")
public class CreditCard extends PanacheEntityBase {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @ManyToOne
  @JoinColumn(name = "customer_id", nullable = false)
  public Customer customer;

  @ManyToOne
  @JoinColumn(name = "account_id", nullable = false)
  public Account account;

  @Column(nullable = false, updatable = false)
  public String number;

  @Column(nullable = false, updatable = false)
  public String name;

  @Column(name = "expiration_date", nullable = false, updatable = false)
  public String expirationDate;

  @Column(nullable = false)
  public String cvv;

  /**
   * Which processor issued this card (e.g. "processor"); used with
   * processorCardId to match webhooks.
   */
  @Column(name = "processor_account_id")
  public String processorAccountId;

  /** Processor's card id; used to match CVV rotation webhooks. */
  @Column(name = "processor_card_id")
  public String processorCardId;

  /** When the current CVV expires (from processor webhook). */
  @Column(name = "cvv_expiration_time")
  public Instant cvvExpirationTime;

  @OneToOne(mappedBy = "creditCard")
  public CreditCardDelivery delivery;

  /*
   * If the credit card is valid, it means that it has been delivered and is ready
   * to be used.
   * If the credit card is not valid, it means that it has not been delivered yet
   * or its data is not correct.
   */
  @Column(nullable = false)
  public Boolean valid;

  @Column(nullable = false)
  public Boolean physical;

  @Column(name = "created_at", nullable = false, updatable = false)
  public Instant createdAt;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  public CreditCardStatus status = CreditCardStatus.BLOCKED;
}