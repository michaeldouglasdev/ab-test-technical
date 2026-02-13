package org.acme.creditcard.service;

import java.time.Instant;
import java.time.ZoneId;

import org.acme.account.entity.Account;
import org.acme.account.repository.AccountRepository;
import org.acme.creditcard.dto.CreatePhysicalCreditCardRequest;
import org.acme.creditcard.dto.CvvRotationWebhookPayload;
import org.acme.creditcard.dto.DeliveryWebhookPayload;
import org.acme.creditcard.entity.CreditCard;
import org.acme.creditcard.entity.CreditCardDelivery;
import org.acme.creditcard.entity.CreditCardDeliveryStatus;
import org.acme.creditcard.entity.CreditCardStatus;
import org.acme.creditcard.client.CardProcessorClient;
import org.acme.creditcard.client.ProcessorCard;
import org.acme.creditcard.client.TransportClient;
import org.acme.creditcard.exception.BusinessRuleException;
import org.acme.creditcard.exception.ResourceNotFoundException;
import org.acme.creditcard.exception.BadRequestException;
import org.acme.creditcard.repository.CreditCardDeliveryRepository;
import org.acme.creditcard.repository.CreditCardRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CreditCardService {

  private final CreditCardRepository creditCardRepository;
  private final CreditCardDeliveryRepository creditCardDeliveryRepository;
  private final AccountRepository accountRepository;
  private final CardProcessorClient cardProcessorClient;
  private final TransportClient transportClient;

  public CreditCardService(
      CreditCardRepository creditCardRepository,
      CreditCardDeliveryRepository creditCardDeliveryRepository,
      AccountRepository accountRepository,
      CardProcessorClient cardProcessorClient,
      TransportClient transportClient) {
    this.creditCardRepository = creditCardRepository;
    this.creditCardDeliveryRepository = creditCardDeliveryRepository;
    this.accountRepository = accountRepository;
    this.cardProcessorClient = cardProcessorClient;
    this.transportClient = transportClient;
  }

  @Transactional
  public CreditCard createVirtualCreditCard(Long accountId) {
    Account account = accountRepository.findById(accountId);
    if (account == null) {
      throw new ResourceNotFoundException("Account not found for id " + accountId);
    }

    CreditCard lastPhysicalCard = creditCardRepository.findLastPhysicalWithDeliveryByAccount(account);
    if (lastPhysicalCard == null) {
      throw new BusinessRuleException(
          "Cannot create virtual card: there is no physical card for this account.");
    }
    if (lastPhysicalCard.delivery == null || lastPhysicalCard.delivery.status == null
        || lastPhysicalCard.delivery.status.stream()
            .noneMatch(s -> CreditCardDeliveryStatus.DELIVERED.equals(s.name))) {
      throw new BusinessRuleException(
          "Cannot create virtual card: the physical card has not been delivered yet.");
    }
    if (!Boolean.TRUE.equals(lastPhysicalCard.valid)) {
      throw new BusinessRuleException(
          "Cannot create virtual card: the physical card has not been validated yet.");
    }

    CreditCard activeOrBlockedVirtual = creditCardRepository
        .find("account = ?1 and physical = false and status in (?2, ?3)", account,
            CreditCardStatus.ACTIVE, CreditCardStatus.BLOCKED)
        .firstResult();
    if (activeOrBlockedVirtual != null) {
      throw new BusinessRuleException(
          "Cannot create virtual card: there is already an active or blocked virtual card. Cancel it first.");
    }

    ProcessorCard processorCard = cardProcessorClient.registerCard();

    CreditCard card = new CreditCard();
    card.account = account;
    card.customer = account.customer;
    card.number = processorCard.number();
    card.name = account.customer.name;
    card.expirationDate = processorCard.expirationDate();
    card.cvv = processorCard.cvv();
    card.physical = Boolean.FALSE;
    card.valid = Boolean.TRUE;
    card.status = CreditCardStatus.ACTIVE;
    card.createdAt = Instant.now();
    card.processorAccountId = processorCard.processorAccountId();
    card.processorCardId = processorCard.processorCardId();
    card.cvvExpirationTime = processorCard.cvvExpirationTime();

    creditCardRepository.persist(card);
    return card;
  }

  /*
   * Creates a physical card for the given account.
   * If a physical card already exists for the account, throws an exception.
   */
  @Transactional
  public CreditCard createPhysicalCard(Long accountId) {
    Account account = accountRepository.findById(accountId);
    if (account == null) {
      throw new ResourceNotFoundException("Account not found for id " + accountId);
    }

    CreditCard existingPhysicalCard = creditCardRepository
        .find("account.id = ?1 and physical = true", accountId)
        .firstResult();

    if (existingPhysicalCard != null) {
      throw new BusinessRuleException("A physical card already exists for account " + accountId);
    }

    ProcessorCard processorCard = cardProcessorClient.registerCard();

    CreditCard card = new CreditCard();
    card.account = account;
    card.customer = account.customer;
    card.number = processorCard.number();
    card.name = account.customer.name;
    card.expirationDate = processorCard.expirationDate();
    card.cvv = processorCard.cvv();
    card.physical = Boolean.TRUE;
    card.valid = Boolean.FALSE;
    card.status = CreditCardStatus.BLOCKED;
    card.createdAt = Instant.now();
    card.processorAccountId = processorCard.processorAccountId();
    card.processorCardId = processorCard.processorCardId();
    card.cvvExpirationTime = processorCard.cvvExpirationTime();

    creditCardRepository.persist(card);

    String trackingId = transportClient.startTransport();
    CreditCardDelivery delivery = new CreditCardDelivery();
    delivery.creditCard = card;
    delivery.trackingCode = trackingId;
    creditCardDeliveryRepository.persist(delivery);
    card.delivery = delivery;

    return card;
  }

  @Transactional
  public CreditCard reissuePhysicalCreditCard(Long accountId, CreatePhysicalCreditCardRequest request) {
    Account account = accountRepository.findById(accountId);
    if (account == null) {
      throw new ResourceNotFoundException("Account not found for id " + accountId);
    }

    CreditCard lastPhysicalCard = creditCardRepository.findLastPhysicalWithDeliveryByAccount(account);

    if (lastPhysicalCard == null) {
      throw new BusinessRuleException("No physical card to reissue for account " + accountId);
    }

    boolean delivered = lastPhysicalCard.delivery != null
        && lastPhysicalCard.delivery.status != null
        && lastPhysicalCard.delivery.status.stream()
            .anyMatch(s -> CreditCardDeliveryStatus.DELIVERED.equals(s.name));
    if (!delivered) {
      throw new BusinessRuleException(
          "Cannot reissue: current physical card has not been delivered yet.");
    }

    lastPhysicalCard.status = CreditCardStatus.CANCELLED;

    ProcessorCard processorCard = cardProcessorClient.registerCard();

    CreditCard card = new CreditCard();
    card.account = account;
    card.customer = account.customer;
    card.number = processorCard.number();
    card.name = account.customer.name;
    card.expirationDate = processorCard.expirationDate();
    card.cvv = processorCard.cvv();
    card.physical = Boolean.TRUE;
    card.valid = Boolean.FALSE;
    card.status = CreditCardStatus.BLOCKED;
    card.createdAt = Instant.now();
    card.processorAccountId = processorCard.processorAccountId();
    card.processorCardId = processorCard.processorCardId();
    card.cvvExpirationTime = processorCard.cvvExpirationTime();

    creditCardRepository.persist(card);

    String trackingId = transportClient.startTransport();
    CreditCardDelivery delivery = new CreditCardDelivery();
    delivery.creditCard = card;
    delivery.trackingCode = trackingId;
    creditCardDeliveryRepository.persist(delivery);
    card.delivery = delivery;

    return card;
  }

  @Transactional
  public void processDeliveryWebhook(DeliveryWebhookPayload payload) {
    CreditCardDelivery delivery = creditCardDeliveryRepository.findByTrackingCode(payload.trackingId);
    if (delivery == null) {
      throw new ResourceNotFoundException("Delivery not found for tracking_id: " + payload.trackingId);
    }

    CreditCardDeliveryStatus status = new CreditCardDeliveryStatus();
    status.delivery = delivery;
    status.name = payload.deliveryStatus;
    status.returnReason = payload.deliveryReturnReason;
    status.deliveryAddress = payload.deliveryAddress;
    status.createdAt = payload.deliveryDate.atZone(ZoneId.systemDefault()).toInstant();
    status.persist();
  }

  @Transactional
  public void processCvvRotationWebhook(CvvRotationWebhookPayload payload) {
    CreditCard card = creditCardRepository
        .find("processorCardId = ?1 and processorAccountId = ?2", payload.cardId, payload.accountId)
        .firstResult();
    if (card == null) {
      throw new ResourceNotFoundException(
          "Card not found for processor card_id: " + payload.cardId + " and processor: " + payload.accountId);
    }
    if (payload.accountId != null && card.account.processorAccountId != null
        && !payload.accountId.equals(card.account.processorAccountId)) {
      throw new BadRequestException("Processor account_id does not match card");
    }

    card.cvv = String.format("%03d", payload.nextCvv);
    card.cvvExpirationTime = payload.expirationDate.atZone(ZoneId.systemDefault()).toInstant();
  }

  @Transactional
  public void validatePhysicalCreditCard(Long accountId, Long cardId) {
    CreditCard card = creditCardRepository
        .find("account.id = ?1 and id = ?2", accountId, cardId)
        .firstResult();
    if (card == null) {
      throw new ResourceNotFoundException(
          "Card not found for id " + cardId + " and account " + accountId);
    }
    card.status = CreditCardStatus.ACTIVE;
    card.valid = Boolean.TRUE;
  }

  @Transactional
  public CreditCard getPhysicalCard(Long accountId) {
    Account account = accountRepository.findById(accountId);
    if (account == null) {
      throw new ResourceNotFoundException("Account not found for id " + accountId);
    }
    CreditCard physical = creditCardRepository.findLastPhysicalWithDeliveryByAccount(account);
    if (physical == null) {
      throw new BusinessRuleException("No physical card for this account.");
    }

    return physical;
  }

  @Transactional
  public void cancelCard(Long accountId, Long cardId) {
    CreditCard card = creditCardRepository
        .find("account.id = ?1 and id = ?2", accountId, cardId)
        .firstResult();
    if (card == null) {
      throw new ResourceNotFoundException(
          "Card not found for id " + cardId + " and account " + accountId);
    }
    card.status = CreditCardStatus.CANCELLED;
  }

  @Transactional
  public void cancelAllForAccount(Long accountId) {
    creditCardRepository.find("account.id = ?1", accountId)
        .list()
        .forEach(card -> {
          card.status = CreditCardStatus.CANCELLED;
        });
  }
}
