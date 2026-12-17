CREATE OR REPLACE FUNCTION get_unused_wagons(
    p_start_date IN DATE,
    p_end_date   IN DATE
)
RETURN SYS_REFCURSOR
AS
    v_rc SYS_REFCURSOR;
BEGIN
    IF p_start_date IS NULL OR p_end_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20010, 'Dates cannot be null');
END IF;

    IF p_start_date > p_end_date THEN
        RAISE_APPLICATION_ERROR(-20011, 'Start date cannot be after end date');
END IF;

OPEN v_rc FOR
SELECT w.plateNumber
FROM Wagon w
WHERE NOT EXISTS (
    SELECT 1
    FROM WagonFreight wf
           INNER JOIN Freight f ON f.freightID = wf.freightID
           INNER JOIN Path p ON p.trainID = f.trainID
    WHERE wf.plateNumber = w.plateNumber
      AND (
        (p.arrivalTime BETWEEN p_start_date AND p_end_date)
            OR (p.departureTime BETWEEN p_start_date AND p_end_date)
        )
)
ORDER BY w.plateNumber;

RETURN v_rc;
END;
/

-- Anonymous block 1
DECLARE
l_rc SYS_REFCURSOR;
    l_plate Wagon.plateNumber%TYPE;
BEGIN
    l_rc := get_unused_wagons(
        TO_DATE('2025-10-01','YYYY-MM-DD'),
        TO_DATE('2025-10-15','YYYY-MM-DD')
    );

    LOOP
FETCH l_rc INTO l_plate;
        EXIT WHEN l_rc%NOTFOUND;
        dbms_output.put_line('Unused Wagon: ' || l_plate);
END LOOP;

CLOSE l_rc;
END;
/

-- Anonymous block 2

DECLARE
l_rc SYS_REFCURSOR;
    l_plate Wagon.plateNumber%TYPE;
BEGIN
    l_rc := get_unused_wagons(TO_DATE('2025-01-01','YYYY-MM-DD'),
                              TO_DATE('2025-10-10','YYYY-MM-DD'));

FETCH l_rc INTO l_plate;
IF l_rc%NOTFOUND THEN
        dbms_output.put_line('No unused wagons in this period.');
ELSE
        dbms_output.put_line('At least one unused wagon exists.');
END IF;

CLOSE l_rc;
END;
/

--Anonymous block 3

BEGIN
    DECLARE
l_rc SYS_REFCURSOR;
BEGIN
        l_rc := get_unused_wagons(NULL, NULL);
END;
END;
/

--Anonymous block 4

BEGIN
    DECLARE
l_rc SYS_REFCURSOR;
BEGIN
        l_rc := get_unused_wagons(
            TO_DATE('2025-12-31','YYYY-MM-DD'),
            TO_DATE('2025-01-01','YYYY-MM-DD')
        );
END;
END;
/
