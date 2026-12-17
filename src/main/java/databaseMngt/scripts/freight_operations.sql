CREATE OR REPLACE FUNCTION get_freights_no_train RETURN SYS_REFCURSOR AS
    v_cursor SYS_REFCURSOR;
BEGIN
    OPEN v_cursor FOR
        SELECT f.freightID, f.origin, f.destination, f.creationDate, f.freightType
        FROM Freight f
        WHERE NOT EXISTS (
            SELECT 1 FROM TrainFreight tf WHERE tf.freightID = f.freightID
        )
        ORDER BY f.creationDate;
    RETURN v_cursor;
END;
/

--Anonymous Block to Test above function
DECLARE
    v_cursor SYS_REFCURSOR;
    v_freightID   Freight.freightID%TYPE;
    v_origin      Freight.origin%TYPE;
    v_destination Freight.destination%TYPE;
    v_creationDate Freight.creationDate%TYPE;
    v_freightType Freight.freightType%TYPE;
    v_count NUMBER := 0;
BEGIN
    v_cursor := get_freights_no_train();

    LOOP
        FETCH v_cursor INTO v_freightID, v_origin, v_destination, v_creationDate, v_freightType;
        EXIT WHEN v_cursor%NOTFOUND;
        v_count := v_count + 1;
        DBMS_OUTPUT.PUT_LINE(
                'Row ' || v_count
                    || ' | freightID=' || NVL(TO_CHAR(v_freightID), '(null)')
                    || ' | origin=' || NVL(TO_CHAR(v_origin), '(null)')
                    || ' | destination=' || NVL(TO_CHAR(v_destination), '(null)')
                    || ' | creationDate=' || NVL(TO_CHAR(v_creationDate, 'YYYY-MM-DD HH24:MI:SS'), '(null)')
                    || ' | freightType=' || NVL(TO_CHAR(v_freightType), '(null)')
        );
    END LOOP;

    CLOSE v_cursor;
    DBMS_OUTPUT.PUT_LINE('Total rows: ' || v_count);

EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN
            CLOSE v_cursor;
        END IF;
        RAISE;
END;
/


CREATE OR REPLACE FUNCTION get_all_stations RETURN SYS_REFCURSOR AS
    v_cursor SYS_REFCURSOR;
BEGIN
    OPEN v_cursor FOR
        SELECT s.facilityID, f.name 
        FROM Station s
        JOIN Facility f ON s.facilityID = f.facilityID;
    RETURN v_cursor;
END;
/


DECLARE
    v_cursor SYS_REFCURSOR;
    v_facilityID Facility.facilityID%TYPE;
    v_name Facility.name%TYPE;
    v_count NUMBER := 0;
BEGIN
    v_cursor := get_all_stations();

    LOOP
        FETCH v_cursor INTO v_facilityID, v_name;
        EXIT WHEN v_cursor%NOTFOUND;
        v_count := v_count + 1;
        DBMS_OUTPUT.PUT_LINE(
                'Row ' || v_count
                    || ' | facilityID=' || v_facilityID
                    || ' | name=' || NVL(v_name, '(null)')
        );
    END LOOP;

    CLOSE v_cursor;
    DBMS_OUTPUT.PUT_LINE('Total rows: ' || v_count);

EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN
            CLOSE v_cursor;
        END IF;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
        RAISE;
END;
/


CREATE OR REPLACE FUNCTION get_all_line_connections RETURN SYS_REFCURSOR AS
    v_cursor SYS_REFCURSOR;
BEGIN
    OPEN v_cursor FOR
        SELECT l.startFacilityID, l.endFacilityID, SUM(s.length) as total_distance
        FROM Line l
        JOIN Segment s ON s.lineID = l.lineID
        GROUP BY l.lineID, l.startFacilityID, l.endFacilityID;
    RETURN v_cursor;
END;
/

DECLARE
    v_cursor        SYS_REFCURSOR;
    v_startFacility Line.startFacilityID%TYPE;
    v_endFacility   Line.endFacilityID%TYPE;
    v_totalDistance NUMBER;
BEGIN
    -- Call the function
    v_cursor := get_all_line_connections;

    -- Fetch and display results
    LOOP
        FETCH v_cursor
            INTO v_startFacility, v_endFacility, v_totalDistance;

        EXIT WHEN v_cursor%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE(
                'Start Facility: ' || v_startFacility ||
                ' | End Facility: ' || v_endFacility ||
                ' | Total Distance: ' || v_totalDistance
        );
    END LOOP;

    CLOSE v_cursor;

EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN
            CLOSE v_cursor;
        END IF;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/
