CREATE OR REPLACE FUNCTION get_route_endpoints(
    p_train_id IN NUMBER
)
RETURN SYS_REFCURSOR
AS
    v_rc SYS_REFCURSOR;
    v_exists NUMBER;
BEGIN

    IF p_train_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20020, 'Train ID cannot be null');
END IF;


SELECT COUNT(*) INTO v_exists
FROM Train
WHERE trainID = p_train_id;

IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20020, 'Train ID does not exist');
END IF;


OPEN v_rc FOR
    SELECT f.name AS facilityName,
           p."order" AS routeOrder
    FROM Facility f
        INNER JOIN Path p on p.facilityID = f.facilityID
    WHERE p.trainID = p_train_id
    AND p.isPlanned = 1
    ORDER BY p."order";

RETURN v_rc;
END;
/




-- Anonymous block 1
DECLARE
l_rc SYS_REFCURSOR;
    l_name VARCHAR2(200);
    l_order NUMBER;
BEGIN
    l_rc := get_route_endpoints(5421);

    LOOP
FETCH l_rc INTO l_name, l_order;
        EXIT WHEN l_rc%NOTFOUND;
        dbms_output.put_line('Facility: ' || l_name || ' (order: ' || l_order || ')');
END LOOP;

CLOSE l_rc;
END;
/


-- Anonymous block 2

DECLARE
l_rc SYS_REFCURSOR;
    l_name VARCHAR2(200);
    l_order NUMBER;
BEGIN
    l_rc := get_route_endpoints(5421);

FETCH l_rc INTO l_name, l_order;

IF l_rc%NOTFOUND THEN
        dbms_output.put_line('No facilities found (train has no path).');
ELSE
        dbms_output.put_line('Facilities exist for this train.');
END IF;

CLOSE l_rc;
END;
/


-- Anonymous block 3
BEGIN
    DECLARE
l_rc SYS_REFCURSOR;
BEGIN
        l_rc := get_route_endpoints(NULL);
END;
END;
/

-- Anonymous block 4

BEGIN
    DECLARE
l_rc SYS_REFCURSOR;
BEGIN
        l_rc := get_route_endpoints(999999); -- invalid train ID
END;
END;
/


