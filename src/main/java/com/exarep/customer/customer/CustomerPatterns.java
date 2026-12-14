package com.exarep.customer.customer;

/** Regular expressions shared by the domain and request records. */
final class CustomerPatterns {

    /** Empty, or a federal Employer Identification Number, for example 12-3456789. */
    static final String TAX_ID = "^([0-9]{2}-[0-9]{7})?$";

    private CustomerPatterns() {
    }
}
