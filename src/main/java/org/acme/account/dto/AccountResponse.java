package org.acme.account.dto;

import org.acme.account.entity.AccountType;

public class AccountResponse {

    public Long id;
    public String accountNumber;
    public AccountType type;

    public static AccountResponse from(org.acme.account.entity.Account account) {
        AccountResponse r = new AccountResponse();
        r.id = account.id;
        r.accountNumber = account.accountNumber;
        r.type = account.type;
        return r;
    }
}
