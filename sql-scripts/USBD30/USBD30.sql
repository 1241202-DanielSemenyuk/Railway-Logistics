CREATE OR REPLACE FUNCTION get_facilities_silo_no_warehouse
RETURN SYS_REFCURSOR
AS
    v_rc SYS_REFCURSOR;
BEGIN
    -- Open the cursor for the specific query logic
    -- join Facility -> BuildingTypeStation -> BuildingType
OPEN v_rc FOR
SELECT f.name
FROM Facility f
         INNER JOIN BuildingTypeStation bts ON f.facilityID = bts.facilityID
         INNER JOIN BuildingType bt ON bts.buildingTypeID = bt.buildingTypeID
WHERE bt.name = 'Grain Silo'
  -- Exclude facilities that also have a Warehouse
  AND NOT EXISTS (
    SELECT 1
    FROM BuildingTypeStation bts2
             INNER JOIN BuildingType bt2 ON bts2.buildingTypeID = bt2.buildingTypeID
    WHERE bts2.facilityID = f.facilityID
      AND bt2.name = 'Warehouse'
)
ORDER BY f.name;

RETURN v_rc;
END;
/

-- Anonymous block 1
DECLARE
l_rc SYS_REFCURSOR;
    l_facility_name Facility.name%TYPE;
BEGIN
    l_rc := get_facilities_silo_no_warehouse;

    LOOP
        -- Extract data from the result set
FETCH l_rc INTO l_facility_name;
        EXIT WHEN l_rc%NOTFOUND; -- Exit when no more rows

        -- Output the result
        dbms_output.put_line('Facility with Silo but no Warehouse: ' || l_facility_name);
END LOOP;

    -- Always close the cursor to free memory
CLOSE l_rc;
END;
/
