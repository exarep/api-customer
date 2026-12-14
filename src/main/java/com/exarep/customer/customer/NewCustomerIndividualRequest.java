package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

@JsonTypeName("INDIVIDUAL")
public record NewCustomerIndividualRequest(
        @NotBlank(message = "{individual.firstName.required}") String firstName,
        @NotBlank(message = "{individual.lastName.required}") String lastName,
        @Past(message = "{individual.dateOfBirth.past}") LocalDate dateOfBirth) implements NewCustomerRequest {

    @Override
    public CustomerIndividual toDomain() {
        return new CustomerIndividual(null, firstName, lastName, dateOfBirth, null, null);
    }
}
