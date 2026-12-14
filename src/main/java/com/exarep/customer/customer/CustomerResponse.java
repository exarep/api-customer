package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDateTime;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/** A customer as returned by the API. {@code customerType} says whether it is an individual or a business. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "customerType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CustomerIndividualResponse.class, name = "INDIVIDUAL"),
    @JsonSubTypes.Type(value = CustomerBusinessResponse.class, name = "BUSINESS")
})
@Schema(
        oneOf = {CustomerIndividualResponse.class, CustomerBusinessResponse.class},
        discriminatorProperty = "customerType",
        discriminatorMapping = {
            @DiscriminatorMapping(value = "INDIVIDUAL", schema = CustomerIndividualResponse.class),
            @DiscriminatorMapping(value = "BUSINESS", schema = CustomerBusinessResponse.class)
        })
public sealed interface CustomerResponse permits CustomerIndividualResponse, CustomerBusinessResponse {

    Integer customerId();

    String displayName();

    LocalDateTime createdAt();

    LocalDateTime updatedAt();

    static CustomerResponse from(Customer customer) {
        return switch (customer) {
            case CustomerIndividual i -> new CustomerIndividualResponse(i.customerId(), i.displayName(),
                    i.firstName(), i.lastName(), i.dateOfBirth(), i.createdAt(), i.updatedAt());
            case CustomerBusiness b -> new CustomerBusinessResponse(b.customerId(), b.displayName(),
                    b.legalName(), b.dbaName(), b.taxId(), b.createdAt(), b.updatedAt());
        };
    }
}
