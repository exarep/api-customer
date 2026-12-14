INSERT INTO customer (customer_id, customer_type) VALUES
    (1, 'INDIVIDUAL'),
    (2, 'INDIVIDUAL'),
    (3, 'INDIVIDUAL'),
    (4, 'BUSINESS'),
    (5, 'BUSINESS'),
    (6, 'BUSINESS');

INSERT INTO customer_individual (customer_id, first_name, last_name, date_of_birth) VALUES
    (1, 'Maria',  'Garcia',  '1985-04-12'),
    (2, 'James',  'Nguyen',  '1979-11-30'),
    (3, 'Ashley', 'Johnson', NULL);

INSERT INTO customer_business (customer_id, legal_name, dba_name, tax_id) VALUES
    (4, 'Lone Star Bakery LLC',     'Lone Star Bakery',    '74-1234567'),
    (5, 'Gulf Coast Logistics Inc', NULL,                  '76-2345678'),
    (6, 'Hill Country Dental PLLC', 'Hill Country Smiles', NULL);
