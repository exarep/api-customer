package com.exarep.customer.customer;

import java.util.List;

/** One page of customers. {@code page} is zero-based; {@code total} counts every match across all pages. */
public record CustomerListResponse(List<CustomerResponse> customers, int page, int size, long total) {

    static CustomerListResponse from(CustomerPage page) {
        return new CustomerListResponse(
                page.customers().stream().map(CustomerResponse::from).toList(), page.page(), page.size(), page.total());
    }
}
