package com.exarep.customer.customer;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/** Body of {@code POST /api/v1/customers}. {@code customerType} selects the individual or business shape. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "customerType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = NewCustomerIndividualRequest.class, name = "INDIVIDUAL"),
    @JsonSubTypes.Type(value = NewCustomerBusinessRequest.class, name = "BUSINESS")
})
@Schema(
        oneOf = {NewCustomerIndividualRequest.class, NewCustomerBusinessRequest.class},
        discriminatorProperty = "customerType",
        discriminatorMapping = {
            @DiscriminatorMapping(value = "INDIVIDUAL", schema = NewCustomerIndividualRequest.class),
            @DiscriminatorMapping(value = "BUSINESS", schema = NewCustomerBusinessRequest.class)
        })
public sealed interface NewCustomerRequest permits NewCustomerIndividualRequest, NewCustomerBusinessRequest {

    Customer toDomain();
}
