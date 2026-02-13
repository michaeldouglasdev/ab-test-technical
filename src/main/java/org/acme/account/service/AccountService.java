package org.acme.account.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.acme.account.entity.Account;
import org.acme.account.entity.AccountStatus;
import org.acme.account.repository.AccountRepository;
import org.acme.creditcard.service.CreditCardService;

@ApplicationScoped
public class AccountService {

  private final AccountRepository accountRepository;
  private final CreditCardService creditCardService;

  public AccountService(AccountRepository accountRepository, CreditCardService creditCardService) {
    this.accountRepository = accountRepository;
    this.creditCardService = creditCardService;
  }

  @Transactional
  public boolean deleteAccount(Long id) {
    Account account = accountRepository.findById(id);
    if (account == null) {
      return false;
    }

    creditCardService.cancelAllForAccount(id);

    account.status = AccountStatus.CANCELLED;

    return true;
  }
}
