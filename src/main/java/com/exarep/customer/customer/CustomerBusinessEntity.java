package com.exarep.customer.customer;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity(name = "CustomerBusiness")
@Table(name = "customer_business")
@DiscriminatorValue("BUSINESS")
@PrimaryKeyJoinColumn(name = "customer_id")
public class CustomerBusinessEntity extends CustomerEntity {

    @NotBlank(message = "{business.legalName.required}")
    @Column(name = "legal_name", nullable = false)
    public String legalName;

    @Column(name = "dba_name")
    public String dbaName;

    @Column(name = "tax_id")
    public String taxId;

    @Override
    public String toString() {
        return "CustomerBusinessEntity{customerId=" + customerId + ", legalName='" + legalName + "', dbaName='"
                + dbaName + "'}";
    }
}
