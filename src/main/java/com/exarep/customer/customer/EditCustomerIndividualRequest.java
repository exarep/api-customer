package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

@JsonTypeName("INDIVIDUAL")
public record EditCustomerIndividualRequest(
        @NotBlank(message = "{individual.firstName.required}") String firstName,
        @NotBlank(message = "{individual.lastName.required}") String lastName,
        @Past(message = "{individual.dateOfBirth.past}") LocalDate dateOfBirth) implements EditCustomerRequest {

    @Override
    public CustomerIndividual toDomain(Integer customerId) {
        return new CustomerIndividual(customerId, firstName, lastName, dateOfBirth, null, null);
    }
}
