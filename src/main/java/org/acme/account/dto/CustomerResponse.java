package org.acme.account.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.acme.account.entity.Customer;

public class CustomerResponse {

    public Long id;
    public String name;
    public String email;
    public String cpf;
    public LocalDate birthDate;
    public String gender;
    public List<AccountResponse> accounts;
    public List<AddressResponse> addresses;

    public static CustomerResponse from(Customer customer) {
        CustomerResponse r = new CustomerResponse();
        r.id = customer.id;
        r.name = customer.name;
        r.email = customer.email;
        r.cpf = customer.cpf;
        r.birthDate = customer.birthDate;
        r.gender = customer.gender;
        if (customer.accounts != null) {
            r.accounts = customer.accounts.stream()
                    .map(AccountResponse::from)
                    .collect(Collectors.toList());
        }
        if (customer.addresses != null) {
            r.addresses = customer.addresses.stream()
                    .map(AddressResponse::from)
                    .collect(Collectors.toList());
        }
        return r;
    }
}
