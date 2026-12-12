ALTER TABLE inventory
ADD CONSTRAINT chk_inventory_item_code_format
CHECK (item_code ~ '^[A-Z]{2}[0-9]{3}$');
