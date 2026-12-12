-- Normalize existing usernames before enforcing case-insensitive uniqueness.
UPDATE clerks SET username = LOWER(BTRIM(username));

CREATE UNIQUE INDEX uq_clerks_username_normalized
    ON clerks (LOWER(BTRIM(username)));

-- Prevent blank catalogue names and units from entering the database.
ALTER TABLE inventory
    ADD CONSTRAINT chk_inventory_name_not_blank CHECK (BTRIM(name) <> ''),
    ADD CONSTRAINT chk_inventory_unit_not_blank CHECK (BTRIM(unit) <> '');

-- Keep clerk identity fields meaningful even if data is written outside the API.
ALTER TABLE clerks
    ADD CONSTRAINT chk_clerk_name_not_blank CHECK (BTRIM(name) <> ''),
    ADD CONSTRAINT chk_clerk_username_not_blank CHECK (BTRIM(username) <> '');
