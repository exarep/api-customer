package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@JsonTypeName("BUSINESS")
public record NewCustomerBusinessRequest(
        @NotBlank(message = "{business.legalName.required}") String legalName,
        String dbaName,
        @Pattern(regexp = CustomerPatterns.TAX_ID, message = "{business.taxId.invalid}") String taxId)
        implements NewCustomerRequest {

    @Override
    public CustomerBusiness toDomain() {
        return new CustomerBusiness(null, legalName, dbaName, taxId, null, null);
    }
}
