package org.acme.account.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "address")
public class Address extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne
    public Customer customer;

    @Column(nullable = false)
    public String street;

    @Column(nullable = false, length = 20)
    public String number;

    @Column(length = 255)
    public String complement;

    @Column(nullable = false)
    public String neighborhood;

    @Column(nullable = false)
    public String city;

    @Column(nullable = false, length = 2)
    public String state;

    @Column(name = "zip_code", nullable = false, length = 9)
    public String zipCode;

    @Column(name = "is_default", nullable = false)
    public Boolean isDefault = Boolean.FALSE;
}
