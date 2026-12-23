UPDATE customers
SET
    first_name = CASE
                     WHEN position(' ' IN btrim(full_name)) > 0
                         THEN split_part(btrim(full_name), ' ', 1)
                     ELSE btrim(full_name)
        END,
    last_name = CASE
                    WHEN position(' ' IN btrim(full_name)) > 0
                        THEN btrim(substr(btrim(full_name), position(' ' IN btrim(full_name)) + 1))
                    ELSE ''
        END
WHERE first_name IS NULL
   OR last_name IS NULL;