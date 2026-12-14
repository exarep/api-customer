package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.LocalDateTime;

@JsonTypeName("BUSINESS")
public record CustomerBusinessResponse(
        Integer customerId,
        String displayName,
        String legalName,
        String dbaName,
        String taxId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) implements CustomerResponse {
}
