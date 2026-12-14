package com.exarep.customer.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerIndividual(
        Integer customerId,
        @NotBlank(message = "{individual.firstName.required}") String firstName,
        @NotBlank(message = "{individual.lastName.required}") String lastName,
        @Past(message = "{individual.dateOfBirth.past}") LocalDate dateOfBirth,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) implements Customer {

    @Override
    public CustomerType customerType() {
        return CustomerType.INDIVIDUAL;
    }

    @Override
    public String displayName() {
        return firstName + " " + lastName;
    }
}
