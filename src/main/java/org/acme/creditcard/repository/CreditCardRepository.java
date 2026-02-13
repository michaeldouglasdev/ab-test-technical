package org.acme.creditcard.repository;

import org.acme.creditcard.entity.CreditCard;
import org.acme.creditcard.entity.CreditCardStatus;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreditCardRepository implements PanacheRepository<CreditCard> {

  /**
   * Last non-cancelled physical card for the account with delivery and delivery
   * statuses loaded in one query. Excludes CANCELLED so after reissue we return
   * the new card, not the cancelled one.
   */
  public CreditCard findLastPhysicalWithDeliveryByAccount(org.acme.account.entity.Account account) {
    return find(
        "SELECT DISTINCT c FROM CreditCard c " +
            "LEFT JOIN FETCH c.delivery d " +
            "LEFT JOIN FETCH d.status " +
            "WHERE c.account = ?1 AND c.physical = true AND c.status <> ?2 " +
            "ORDER BY c.createdAt DESC",
        account, CreditCardStatus.CANCELLED)
        .firstResult();
  }
}
