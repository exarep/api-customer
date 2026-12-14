package com.exarep.customer.customer;

import java.util.List;

public record CustomerPage(List<Customer> customers, int page, int size, long total) {
}
