package com.exarep.customer.customer;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class CustomerRepository implements PanacheRepositoryBase<CustomerEntity, Integer> {

    /** Joins both subtypes so queries can reach the name columns whichever type a customer is. */
    private static final String FROM = "from Customer c"
            + " left join CustomerIndividual i on i.customerId = c.customerId"
            + " left join CustomerBusiness b on b.customerId = c.customerId";

    /** Lower-cased display name: legal name for a business, first and last name for an individual. */
    private static final String DISPLAY_NAME = "lower(coalesce(b.legalName, concat(i.firstName, ' ', i.lastName)))";

    public Optional<CustomerEntity> findByCustomerId(Integer customerId) {
        return findByIdOptional(customerId);
    }

    /**
     * Inserts a new customer, taking its ID from the sequence for its type: businesses start at 1000000000 and
     * individuals at 2000000000.
     */
    public void persistNew(CustomerEntity entity) {
        String sequence = switch (entity) {
            case CustomerBusinessEntity _ -> "customer_business_customer_id_seq";
            case CustomerIndividualEntity _ -> "customer_individual_customer_id_seq";
            default -> throw new IllegalArgumentException("Unknown customer entity " + entity.getClass());
        };
        Number next = (Number) getEntityManager()
                .createNativeQuery("select nextval('" + sequence + "')")
                .getSingleResult();
        entity.customerId = next.intValue();
        persistAndFlush(entity);
    }

    /**
     * Customers matching an optional type and an optional case-insensitive search on display name, ordered by
     * display name.
     */
    public List<CustomerEntity> search(Optional<CustomerType> type, Optional<String> search, int page, int size) {
        Filter filter = filter(type, search);
        return find("select c " + FROM + filter.where() + " order by " + DISPLAY_NAME + ", c.customerId",
                        filter.parameters())
                .page(Page.of(page, size))
                .list();
    }

    public long countMatching(Optional<CustomerType> type, Optional<String> search) {
        Filter filter = filter(type, search);
        return count(FROM + filter.where(), filter.parameters());
    }

    private record Filter(String where, Map<String, Object> parameters) {
    }

    private static Filter filter(Optional<CustomerType> type, Optional<String> search) {
        List<String> clauses = new ArrayList<>();
        Map<String, Object> parameters = new HashMap<>();
        type.ifPresent(t -> clauses.add(switch (t) {
            case INDIVIDUAL -> "type(c) = CustomerIndividual";
            case BUSINESS -> "type(c) = CustomerBusiness";
        }));
        search.ifPresent(s -> {
            clauses.add(DISPLAY_NAME + " like :search escape '\\'");
            parameters.put("search", "%" + escapeLike(s.toLowerCase(Locale.ROOT)) + "%");
        });
        String where = clauses.isEmpty() ? "" : " where " + String.join(" and ", clauses);
        return new Filter(where, parameters);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
