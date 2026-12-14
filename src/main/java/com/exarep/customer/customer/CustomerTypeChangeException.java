package com.exarep.customer.customer;

/** Thrown when an update would change a customer from an individual to a business or back. */
public class CustomerTypeChangeException extends RuntimeException {

    public CustomerTypeChangeException(Integer customerId, CustomerType current, CustomerType requested) {
        super("Customer " + customerId + " is " + current + " and cannot be changed to " + requested);
    }
}
