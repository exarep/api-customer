package com.exarep.customer.customer;

import java.time.LocalDateTime;

/**
 * A customer of the retail electricity provider: either a {@link CustomerIndividual} or a {@link CustomerBusiness}.
 */
public sealed interface Customer permits CustomerIndividual, CustomerBusiness {

    Integer customerId();

    LocalDateTime createdAt();

    LocalDateTime updatedAt();

    CustomerType customerType();

    /** The name staff see in lists and search results. */
    String displayName();
}
