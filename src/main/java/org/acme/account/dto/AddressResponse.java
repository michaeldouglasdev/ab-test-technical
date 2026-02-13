package org.acme.account.dto;

import org.acme.account.entity.Address;

public class AddressResponse {

    public Long id;
    public String street;
    public String number;
    public String complement;
    public String neighborhood;
    public String city;
    public String state;
    public String zipCode;
    public Boolean isDefault;

    public static AddressResponse from(Address address) {
        AddressResponse r = new AddressResponse();
        r.id = address.id;
        r.street = address.street;
        r.number = address.number;
        r.complement = address.complement;
        r.neighborhood = address.neighborhood;
        r.city = address.city;
        r.state = address.state;
        r.zipCode = address.zipCode;
        r.isDefault = address.isDefault;
        return r;
    }
}
