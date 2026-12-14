package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/** Body of {@code PUT /api/v1/customers/{customerId}}. {@code customerType} selects the individual or business shape. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "customerType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = EditCustomerIndividualRequest.class, name = "INDIVIDUAL"),
    @JsonSubTypes.Type(value = EditCustomerBusinessRequest.class, name = "BUSINESS")
})
@Schema(
        oneOf = {EditCustomerIndividualRequest.class, EditCustomerBusinessRequest.class},
        discriminatorProperty = "customerType",
        discriminatorMapping = {
            @DiscriminatorMapping(value = "INDIVIDUAL", schema = EditCustomerIndividualRequest.class),
            @DiscriminatorMapping(value = "BUSINESS", schema = EditCustomerBusinessRequest.class)
        })
public sealed interface EditCustomerRequest permits EditCustomerIndividualRequest, EditCustomerBusinessRequest {

    Customer toDomain(Integer customerId);
}
