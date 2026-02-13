package org.acme.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddressRequest {

    @NotBlank(message = "street is required")
    public String street;

    @NotBlank(message = "number is required")
    @Size(max = 20)
    public String number;

    @Size(max = 255)
    public String complement;

    @NotBlank(message = "neighborhood is required")
    public String neighborhood;

    @NotBlank(message = "city is required")
    public String city;

    @NotBlank(message = "state is required")
    @Size(min = 2, max = 2, message = "state must be 2 characters (UF)")
    public String state;

    @NotBlank(message = "zipCode is required")
    @Size(min = 8, max = 9, message = "zipCode must be 8 or 9 characters")
    public String zipCode;
}
