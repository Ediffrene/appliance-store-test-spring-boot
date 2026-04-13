CREATE INDEX idx_appliance_name ON appliance(name);
CREATE INDEX idx_appliance_manufacturer ON appliance(manufacturer_id);
CREATE INDEX idx_orders_client ON orders(client_id);