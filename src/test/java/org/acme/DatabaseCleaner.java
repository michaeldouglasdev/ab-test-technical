package org.acme;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;

/**
 * Truncates all application tables so tests run against a clean database.
 * Only intended for test scope (lives in src/test).
 */
@ApplicationScoped
public class DatabaseCleaner {

  private final EntityManager entityManager;

  public DatabaseCleaner(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Transactional(TxType.REQUIRES_NEW)
  public void truncateAll() {
    entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE credit_card_delivery_status").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE credit_card_delivery").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE credit_card").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE address").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE account").executeUpdate();
    entityManager.createNativeQuery("TRUNCATE TABLE customer").executeUpdate();
    entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
  }
}
