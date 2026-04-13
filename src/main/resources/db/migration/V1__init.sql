-- CLIENT
CREATE TABLE client (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    card VARCHAR(255)
);

-- EMPLOYEE
CREATE TABLE employee (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    department VARCHAR(255)
);

-- MANUFACTURER
CREATE TABLE manufacturer (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

-- APPLIANCE
CREATE TABLE appliance (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    model VARCHAR(255),
    characteristic TEXT,
    description TEXT,
    power INTEGER,
    price NUMERIC(15,2),

    category VARCHAR(50),
    power_type VARCHAR(50),

    manufacturer_id BIGINT,
    CONSTRAINT fk_appliance_manufacturer
        FOREIGN KEY (manufacturer_id)
        REFERENCES manufacturer(id)
        ON DELETE SET NULL
);

-- ORDERS
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,

    employee_id BIGINT,
    client_id BIGINT,

    approved BOOLEAN,
    paid BOOLEAN,

    CONSTRAINT fk_orders_employee
        FOREIGN KEY (employee_id)
        REFERENCES employee(id)
        ON DELETE SET NULL,

    CONSTRAINT fk_orders_client
        FOREIGN KEY (client_id)
        REFERENCES client(id)
        ON DELETE SET NULL
);

-- ORDER_ROW
CREATE TABLE order_row (
    id BIGSERIAL PRIMARY KEY,

    order_id BIGINT,
    appliance_id BIGINT,

    number BIGINT,
    amount NUMERIC(15,2),

    CONSTRAINT fk_orderrow_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_orderrow_appliance
        FOREIGN KEY (appliance_id)
        REFERENCES appliance(id)
        ON DELETE SET NULL
);