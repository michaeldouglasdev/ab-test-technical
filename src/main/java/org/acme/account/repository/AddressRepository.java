package org.acme.account.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.account.entity.Address;

@ApplicationScoped
public class AddressRepository implements PanacheRepository<Address> {
}
