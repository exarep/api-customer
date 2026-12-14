package com.exarep.customer.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public record CustomerBusiness(
        Integer customerId,
        @NotBlank(message = "{business.legalName.required}") String legalName,
        String dbaName,
        @Pattern(regexp = CustomerPatterns.TAX_ID, message = "{business.taxId.invalid}") String taxId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) implements Customer {

    @Override
    public CustomerType customerType() {
        return CustomerType.BUSINESS;
    }

    @Override
    public String displayName() {
        return legalName;
    }
}
