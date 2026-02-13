package org.acme.account.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

import org.hibernate.validator.constraints.br.CPF;

public class CreateCustomerRequest {

    @NotBlank(message = "name is required")
    public String name;

    @NotBlank(message = "email is required")
    @Email
    public String email;

    @NotBlank(message = "cpf is required")
    @CPF(message = "cpf is invalid")
    public String cpf;

    @NotNull(message = "birthDate is required")
    @Past
    public LocalDate birthDate;

    @NotBlank(message = "gender is required")
    public String gender;

    @NotNull(message = "address is required")
    @Valid
    public AddressRequest address;
}
