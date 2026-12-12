-- Item codes use exactly two uppercase letters followed by three digits (for example PD001).
-- Input normalization to uppercase is performed by the InventoryService before persistence.
ALTER TABLE inventory
    ADD CONSTRAINT chk_inventory_item_code_format
    CHECK (item_code ~ '^[A-Z]{2}[0-9]{3}$');
