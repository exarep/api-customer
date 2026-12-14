package com.exarep.customer.customer;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity(name = "CustomerIndividual")
@Table(name = "customer_individual")
@DiscriminatorValue("INDIVIDUAL")
@PrimaryKeyJoinColumn(name = "customer_id")
public class CustomerIndividualEntity extends CustomerEntity {

    @NotBlank(message = "{individual.firstName.required}")
    @Column(name = "first_name", nullable = false)
    public String firstName;

    @NotBlank(message = "{individual.lastName.required}")
    @Column(name = "last_name", nullable = false)
    public String lastName;

    @Column(name = "date_of_birth")
    public LocalDate dateOfBirth;

    @Override
    public String toString() {
        return "CustomerIndividualEntity{customerId=" + customerId + ", firstName='" + firstName + "', lastName='"
                + lastName + "'}";
    }
}
