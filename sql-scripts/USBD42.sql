-- USBD42: As a Freight Manager, I want to register a train movement in the database.
-- If the train stopped at the facility, the departure time shall also be registered.
CREATE OR REPLACE PROCEDURE prc_register_train_movement (
        p_path_id Path.pathID %TYPE,
        p_path_order Path.pathOrder %TYPE,
        p_train_id Path.trainID %TYPE,
        p_facility_id Path.facilityID %TYPE,
        p_arrival_time Path.arrivalTime %TYPE,
        p_departure_time PathDeparture.departureTime %TYPE DEFAULT NULL
    ) AS
BEGIN -- 1. Insert into Path using provided ID and Order
    INSERT INTO Path (
            pathID,
            pathOrder,
            trainID,
            isPlanned,
            facilityID,
            arrivalTime
        )
    VALUES (
            p_path_id,
            p_path_order,
            p_train_id,
            '0',
            p_facility_id,
            p_arrival_time
        );
    -- 2. If departure time is provided, insert into PathDeparture
    IF p_departure_time IS NOT NULL THEN
        INSERT INTO PathDeparture (pathID, departureTime)
        VALUES (p_path_id, p_departure_time);
    END IF;

END;
/


CREATE OR REPLACE PROCEDURE prc_exec_register_train_movement (
    p_path_id         IN Path.pathID%TYPE,
    p_path_order      IN Path.pathOrder%TYPE,
    p_train_id        IN Path.trainID%TYPE,
    p_facility_id     IN Path.facilityID%TYPE,
    p_arrival_time    IN Path.arrivalTime%TYPE,
    p_departure_time  IN PathDeparture.departureTime%TYPE DEFAULT NULL
) AS
BEGIN
    prc_register_train_movement(
            p_path_id         => p_path_id,
            p_path_order      => p_path_order,
            p_train_id        => p_train_id,
            p_facility_id     => p_facility_id,
            p_arrival_time    => p_arrival_time,
            p_departure_time  => p_departure_time
    );

    COMMIT;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error registering train movement: ' || SQLERRM);
END;
/

CREATE OR REPLACE FUNCTION fn_test_register_train_movement (
    p_path_id         IN Path.pathID%TYPE,
    p_path_order      IN Path.pathOrder%TYPE,
    p_train_id        IN Path.trainID%TYPE,
    p_facility_id     IN Path.facilityID%TYPE,
    p_arrival_time    IN Path.arrivalTime%TYPE,
    p_departure_time  IN PathDeparture.departureTime%TYPE DEFAULT NULL
) RETURN NUMBER IS
BEGIN

    SAVEPOINT start_test;

    INSERT INTO Path (
        pathID,
        pathOrder,
        trainID,
        isPlanned,
        facilityID,
        arrivalTime
    )
    VALUES (
               p_path_id,
               p_path_order,
               p_train_id,
               '0',
               p_facility_id,
               p_arrival_time
           );
    -- 2. If departure time is provided, insert into PathDeparture
    IF p_departure_time IS NOT NULL THEN
        INSERT INTO PathDeparture (pathID, departureTime)
        VALUES (p_path_id, p_departure_time);
    END IF;

    ROLLBACK;      -- keep database clean for tests
    RETURN 0;      -- success

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RETURN SQLCODE;
END;
/

------------------------------------------------------------
-- TEST 1: Simple Movement (arrival only)
------------------------------------------------------------
DECLARE
    v_train_id     Train.trainID%TYPE := 9999;
    v_result       NUMBER;
    -- Constants for setup
    v_operator_vat Train.operatorVat%TYPE := 'PT509017800'; -- Medway
    v_facility_id  Facility.facilityID%TYPE := 50; -- Leixoes
BEGIN

    -- Create specific train for this test
    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (v_train_id, v_operator_vat, 500, TIMESTAMP '2025-01-01 08:00:00');

    -- === EXECUTE TEST ===
    v_result := fn_test_register_train_movement(
            p_path_id        => 9001,
            p_path_order     => 1,
            p_train_id       => v_train_id,
            p_facility_id    => v_facility_id,
            p_arrival_time   => TIMESTAMP '2025-10-03 09:00:00',
            p_departure_time => NULL
                );

    ROLLBACK;
    -- === VALIDATE ===
    IF v_result = 0 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 1 (Simple Movement): Returned 0.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAILURE] Test 1 (Simple Movement): Expected 0, got ' || v_result);
    END IF;
END;
/

DECLARE
    v_train_id     Train.trainID%TYPE := 9999;
    v_result       NUMBER;
    v_operator_vat Train.operatorVat%TYPE := 'PT509017800';
    v_facility_id  Facility.facilityID%TYPE := 48; -- Leca do Balio
BEGIN


    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (v_train_id, v_operator_vat, 500, TIMESTAMP '2025-01-01 08:00:00');



    -- === EXECUTE TEST ===
    v_result := fn_test_register_train_movement(
            p_path_id        => 9002,
            p_path_order     => 1,
            p_train_id       => v_train_id,
            p_facility_id    => v_facility_id,
            p_arrival_time   => TIMESTAMP '2025-10-03 09:30:00',
            p_departure_time => TIMESTAMP '2025-10-03 09:45:00'
                );

    ROLLBACK;

    -- === VALIDATE ===
    IF v_result = 0 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 2 (With Departure): Returned 0.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAILURE] Test 2 (With Departure): Expected 0, got ' || v_result);
    END IF;
END;
/

DECLARE
    v_train_id     Train.trainID%TYPE := 9999;
    v_result       NUMBER;
    v_operator_vat Train.operatorVat%TYPE := 'PT509017800';
    v_facility_id  Facility.facilityID%TYPE := 45; -- Sao Mamede
BEGIN


    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (v_train_id, v_operator_vat, 500, TIMESTAMP '2025-01-01 08:00:00');

    -- === EXECUTE TEST ===
    -- Trying to depart (09:59) before arriving (10:00)
    v_result := fn_test_register_train_movement(
            p_path_id        => 9003,
            p_path_order     => 1,
            p_train_id       => v_train_id,
            p_facility_id    => v_facility_id,
            p_arrival_time   => TIMESTAMP '2025-10-03 10:00:00',
            p_departure_time => TIMESTAMP '2025-10-03 09:59:00'
                );

    -- === VALIDATE ===
    IF v_result = -20006 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 3 (Invalid Departure Time): Error -20006 caught.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAILURE] Test 3 (Invalid Departure Time): Expected -20006, got ' || v_result);
    END IF;
END;
/

DECLARE
    v_train_id     Train.trainID%TYPE := 9999;
    v_result       NUMBER;
    v_operator_vat Train.operatorVat%TYPE := 'PT509017800';
    v_facility_id  Facility.facilityID%TYPE := 43; -- Contumil
BEGIN

    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (v_train_id, v_operator_vat, 500, TIMESTAMP '2025-01-01 08:00:00');

    -- PRE-CONDITION: Insert a step at 09:30 manually to force conflict
    INSERT INTO Path (pathID, pathOrder, trainID, isPlanned, facilityID, arrivalTime)
    VALUES (9000, 1, v_train_id, '0', 48, TIMESTAMP '2025-10-03 09:30:00');

    -- === EXECUTE TEST ===
    -- Trying to insert order 3 at 09:00 (Before order 2)
    v_result := fn_test_register_train_movement(
            p_path_id        => 9004,
            p_path_order     => 2,
            p_train_id       => v_train_id,
            p_facility_id    => v_facility_id,
            p_arrival_time   => TIMESTAMP '2025-10-03 09:00:00',
            p_departure_time => NULL
                );

    -- === VALIDATE ===
    IF v_result = -20011 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 4 (Chronology): Error -20011 caught.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAILURE] Test 4 (Chronology): Expected -20011, got ' || v_result);
    END IF;
END;
/

DECLARE
    v_train_id     Train.trainID%TYPE := 9999;
    v_result       NUMBER;
    v_operator_vat Train.operatorVat%TYPE := 'PT509017800';
BEGIN

    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (v_train_id, v_operator_vat, 500, TIMESTAMP '2025-01-01 08:00:00');

    -- === EXECUTE TEST ===
    -- Facility 999999 does not exist
    v_result := fn_test_register_train_movement(
            p_path_id        => 9005,
            p_path_order     => 1,
            p_train_id       => v_train_id,
            p_facility_id    => 999999,
            p_arrival_time   => TIMESTAMP '2025-10-03 12:00:00',
            p_departure_time => NULL
                );

    -- === VALIDATE ===
    IF v_result = -2291 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 5 (Invalid Facility): FK Error -2291 caught.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAILURE] Test 5 (Invalid Facility): Expected -2291, got ' || v_result);
    END IF;
END;
/