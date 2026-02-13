package org.acme.account.service;

import java.security.SecureRandom;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.acme.account.dto.CreateCustomerRequest;
import org.acme.account.entity.Account;
import org.acme.account.entity.Address;
import org.acme.account.entity.AccountType;
import org.acme.account.entity.Customer;
import org.acme.account.repository.AccountRepository;
import org.acme.account.repository.AddressRepository;
import org.acme.account.repository.CustomerRepository;
import org.acme.creditcard.service.CreditCardService;

@ApplicationScoped
public class CustomerService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ACCOUNT_NUMBER_LENGTH = 16;
    private static final int MAX_UNIQUE_ATTEMPTS = 10;

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AddressRepository addressRepository;
    private final CreditCardService creditCardService;

    public CustomerService(CustomerRepository customerRepository, AccountRepository accountRepository,
            AddressRepository addressRepository, CreditCardService creditCardService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.addressRepository = addressRepository;
        this.creditCardService = creditCardService;
    }

    @Transactional
    public CreateCustomerResponse createCustomer(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.name = request.name;
        customer.email = request.email;
        customer.cpf = request.cpf;
        customer.birthDate = request.birthDate;
        customer.gender = request.gender;
        customerRepository.persist(customer);

        String accountNumber = generateUniqueAccountNumber();
        Account account = new Account();
        account.accountNumber = accountNumber;
        account.type = AccountType.CHECKING;
        account.customer = customer;
        accountRepository.persist(account);

        Address address = new Address();
        address.customer = customer;
        address.street = request.address.street;
        address.number = request.address.number;
        address.complement = request.address.complement;
        address.neighborhood = request.address.neighborhood;
        address.city = request.address.city;
        address.state = request.address.state;
        address.zipCode = request.address.zipCode;
        address.isDefault = Boolean.TRUE;
        addressRepository.persist(address);

        creditCardService.createPhysicalCard(account.id);

        return new CreateCustomerResponse(customer, account);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public List<Customer> listAll() {
        return customerRepository.listAll();
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public Customer findById(Long id) {
        return customerRepository.findById(id);
    }

    private String generateUniqueAccountNumber() {
        for (int attempt = 0; attempt < MAX_UNIQUE_ATTEMPTS; attempt++) {
            String number = generateDigits(ACCOUNT_NUMBER_LENGTH);
            boolean accountNumberAlreadyExists = accountRepository.find("accountNumber", number).firstResult() != null;

            if (!accountNumberAlreadyExists) {
                return number;
            }
        }
        throw new IllegalStateException(
                "Could not generate unique account number after " + MAX_UNIQUE_ATTEMPTS + " attempts");
    }

    private static String generateDigits(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    public static final class CreateCustomerResponse {
        public final Customer customer;
        public final Account account;

        public CreateCustomerResponse(Customer customer, Account account) {
            this.customer = customer;
            this.account = account;
        }
    }
}
