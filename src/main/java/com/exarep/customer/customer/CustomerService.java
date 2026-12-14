package com.exarep.customer.customer;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Optional;

@ApplicationScoped
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Optional<Customer> findById(Integer customerId) {
        return customerRepository.findByCustomerId(customerId).map(CustomerService::toDomain);
    }

    public CustomerPage list(
            Optional<CustomerType> type,
            Optional<String> search,
            @Min(value = 0, message = "{customer.page.min}") int page,
            @Min(value = 1, message = "{customer.size.range}") @Max(value = 100, message = "{customer.size.range}") int size) {
        Optional<String> term = search.map(String::strip).filter(s -> !s.isEmpty());
        return new CustomerPage(
                customerRepository.search(type, term, page, size).stream().map(CustomerService::toDomain).toList(),
                page,
                size,
                customerRepository.countMatching(type, term));
    }

    @Transactional
    public Customer create(@NotNull @Valid Customer customer) {
        CustomerEntity entity = switch (customer) {
            case CustomerIndividual individual -> apply(individual, new CustomerIndividualEntity());
            case CustomerBusiness business -> apply(business, new CustomerBusinessEntity());
        };
        customerRepository.persistNew(entity);
        return toDomain(entity);
    }

    /**
     * Replaces a customer's details. Empty if the customer does not exist.
     *
     * @throws CustomerTypeChangeException if the update would turn an individual into a business or back
     */
    @Transactional
    public Optional<Customer> update(@NotNull @Valid Customer customer) {
        return customerRepository.findByCustomerId(customer.customerId()).map(entity -> {
            switch (customer) {
                case CustomerIndividual individual when entity instanceof CustomerIndividualEntity e ->
                        apply(individual, e);
                case CustomerBusiness business when entity instanceof CustomerBusinessEntity e -> apply(business, e);
                default -> throw new CustomerTypeChangeException(
                        customer.customerId(), toDomain(entity).customerType(), customer.customerType());
            }
            customerRepository.flush();
            return toDomain(entity);
        });
    }

    /** Deletes a customer and its individual or business details. False if the customer does not exist. */
    @Transactional
    public boolean delete(Integer customerId) {
        return customerRepository.deleteById(customerId);
    }

    private static CustomerIndividualEntity apply(CustomerIndividual individual, CustomerIndividualEntity entity) {
        entity.firstName = individual.firstName().strip();
        entity.lastName = individual.lastName().strip();
        entity.dateOfBirth = individual.dateOfBirth();
        return entity;
    }

    private static CustomerBusinessEntity apply(CustomerBusiness business, CustomerBusinessEntity entity) {
        entity.legalName = business.legalName().strip();
        entity.dbaName = blankToNull(business.dbaName());
        entity.taxId = blankToNull(business.taxId());
        return entity;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static Customer toDomain(CustomerEntity entity) {
        return switch (entity) {
            case CustomerIndividualEntity e -> new CustomerIndividual(
                    e.customerId, e.firstName, e.lastName, e.dateOfBirth, e.createdAt, e.updatedAt);
            case CustomerBusinessEntity e -> new CustomerBusiness(
                    e.customerId, e.legalName, e.dbaName, e.taxId, e.createdAt, e.updatedAt);
            default -> throw new IllegalStateException("Unknown customer entity " + entity.getClass());
        };
    }
}
