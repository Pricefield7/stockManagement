-- GST numbers identify registered vendors and must not be duplicated.
-- Vendors without a GST number may keep this field null or blank.
CREATE UNIQUE INDEX uq_vendors_gst_number
    ON vendors (LOWER(BTRIM(gst_number)))
    WHERE gst_number IS NOT NULL AND BTRIM(gst_number) <> '';
