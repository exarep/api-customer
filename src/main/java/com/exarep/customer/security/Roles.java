package com.exarep.customer.security;

/**
 * Roles checked by {@code @RolesAllowed}. They are read from the access token's roles claims.
 */
public interface Roles {
    String CUSTOMER_READ = "customer-read";
    String CUSTOMER_WRITE = "customer-write";
}
