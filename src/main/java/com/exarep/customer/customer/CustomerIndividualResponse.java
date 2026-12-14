package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonTypeName("INDIVIDUAL")
public record CustomerIndividualResponse(
        Integer customerId,
        String displayName,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) implements CustomerResponse {
}
