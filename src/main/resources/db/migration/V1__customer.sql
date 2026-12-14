-- Business and individual customers draw IDs from separate sequences, so the first digit of a customer ID
-- tells staff which kind of customer it is: 1xxxxxxxxx is a business, 2xxxxxxxxx is an individual.
CREATE SEQUENCE customer_business_customer_id_seq AS INT START 1000000000 MAXVALUE 1999999999;
CREATE SEQUENCE customer_individual_customer_id_seq AS INT START 2000000000;

CREATE TABLE customer (
    customer_id   INT       PRIMARY KEY,
    customer_type TEXT      NOT NULL CHECK (customer_type IN ('INDIVIDUAL', 'BUSINESS')),
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE customer_individual (
    customer_id   INT  PRIMARY KEY REFERENCES customer (customer_id) ON DELETE CASCADE,
    first_name    TEXT NOT NULL,
    last_name     TEXT NOT NULL,
    date_of_birth DATE
);

CREATE TABLE customer_business (
    customer_id INT  PRIMARY KEY REFERENCES customer (customer_id) ON DELETE CASCADE,
    legal_name  TEXT NOT NULL,
    dba_name    TEXT,
    tax_id      TEXT
);
