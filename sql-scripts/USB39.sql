CREATE OR REPLACE PROCEDURE prc_associate_locomotive_to_train (
    p_train_id     IN NUMBER,
    p_plate_number IN VARCHAR2
) AS
BEGIN
    -- Insert the locomotive into the train
    INSERT INTO TrainLocomotive (trainID, plateNumber)
    VALUES (p_train_id, p_plate_number);
END;
/

CREATE OR REPLACE PROCEDURE prc_exec_associate_loco (
    p_train_id     IN Train.trainID%TYPE,
    p_plate_number IN Locomotive.plateNumber%TYPE
) AS
BEGIN
    -- Execute the main procedure
    prc_associate_locomotive_to_train(
            p_train_id     => p_train_id,
            p_plate_number => p_plate_number
    );

    -- Make changes permanent
    COMMIT;


EXCEPTION
    WHEN OTHERS THEN
        -- Print error to console as requested
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
        ROLLBACK;
END;
/


CREATE OR REPLACE FUNCTION fn_test_associate_loco (
    p_train_id     IN Train.trainID%TYPE,
    p_plate_number IN Locomotive.plateNumber%TYPE
) RETURN NUMBER IS
BEGIN
    prc_associate_locomotive_to_train(
            p_train_id     => p_train_id,
            p_plate_number => p_plate_number
    );

    ROLLBACK;
    RETURN 0;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RETURN SQLCODE;
END;
/


-- UNIT TESTS
DECLARE
    -- Control Variables
    v_train_id      Train.trainID%TYPE := 5421;
    v_loco_valid    Locomotive.plateNumber%TYPE := '5630';
    v_loco_invalid  VARCHAR2(50) := 'INVALID-99';
    v_loco_other_op Locomotive.plateNumber%TYPE := '335.001';

    -- Variables for Setup/Teardown
    v_original_date DATE;
    v_original_len  NUMBER;
    v_original_fac  NUMBER;

    -- Variable to store the result from the function
    v_result        NUMBER;

BEGIN
    DBMS_OUTPUT.PUT_LINE('=== START OF UNIT TESTS (Wrapper Function Only) ===');

    ---------------------------------------------------------------------------
    -- TEST 1: Invalid Plate Number
    -- Expected: -20015
    ---------------------------------------------------------------------------
    v_result := fn_test_associate_loco(v_train_id, v_loco_invalid);

    IF v_result = -20015 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 1: Error -20015 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 1: Expected -20015, got: ' || v_result);
    END IF;

    ---------------------------------------------------------------------------
    -- TEST 2: Operator Mismatch
    -- Expected: -20016
    ---------------------------------------------------------------------------
    v_result := fn_test_associate_loco(v_train_id, v_loco_other_op);

    IF v_result = -20016 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 2: Error -20016 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 2: Expected -20016, got: ' || v_result);
    END IF;

    ---------------------------------------------------------------------------
    -- TEST 3: Locomotive Out of Service
    -- Expected: -20019
    ---------------------------------------------------------------------------
    -- Setup
    SELECT service INTO v_original_date FROM RollingStock WHERE plateNumber = v_loco_valid;
    UPDATE RollingStock SET service = TO_DATE('01-01-2030', 'DD-MM-YYYY') WHERE plateNumber = v_loco_valid;

    -- Execution
    v_result := fn_test_associate_loco(v_train_id, v_loco_valid);

    IF v_result = -20019 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 3: Error -20019 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 3: Expected -20019, got: ' || v_result);
    END IF;

    -- Teardown
    UPDATE RollingStock SET service = v_original_date WHERE plateNumber = v_loco_valid;

    ---------------------------------------------------------------------------
    -- TEST 4: Length Exceeded
    -- Expected: -20001
    ---------------------------------------------------------------------------
    -- Setup
    SELECT maxLength INTO v_original_len FROM Train WHERE trainID = v_train_id;
    UPDATE Train SET maxLength = 1 WHERE trainID = v_train_id;

    -- Execution
    v_result := fn_test_associate_loco(v_train_id, v_loco_valid);

    IF v_result = -20001 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 4: Error -20001 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 4: Expected -20001, got: ' || v_result);
    END IF;

    -- Teardown
    UPDATE Train SET maxLength = v_original_len WHERE trainID = v_train_id;

    ---------------------------------------------------------------------------
    -- TEST 5: Unscheduled Train (No Path)
    -- Expected: -20018
    ---------------------------------------------------------------------------
    -- Setup
    INSERT INTO Train (trainID, operatorVat, maxLength, scheduledStart)
    VALUES (9999, 'PT509017800', 500, SYSDATE);

    -- Execution
    v_result := fn_test_associate_loco(9999, v_loco_valid);

    IF v_result = -20018 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 5: Error -20018 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 5: Expected -20018, got: ' || v_result);
    END IF;

    -- Teardown
    DELETE FROM Train WHERE trainID = 9999;

    ---------------------------------------------------------------------------
    -- TEST 6: Wrong Location
    -- Expected: -20017
    ---------------------------------------------------------------------------
    -- Setup
    SELECT homeFacilityID INTO v_original_fac FROM RollingStock WHERE plateNumber = v_loco_valid;
    UPDATE RollingStock SET homeFacilityID = 5 WHERE plateNumber = v_loco_valid;

    -- Execution
    v_result := fn_test_associate_loco(v_train_id, v_loco_valid);

    IF v_result = -20017 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 6: Error -20017 correctly returned.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 6: Expected -20017, got: ' || v_result);
    END IF;

    -- Teardown
    UPDATE RollingStock SET homeFacilityID = v_original_fac WHERE plateNumber = v_loco_valid;

    ---------------------------------------------------------------------------
    -- TEST 7: Success (Happy Path)
    -- Expected: 0
    ---------------------------------------------------------------------------
    v_result := fn_test_associate_loco(v_train_id, v_loco_valid);

    IF v_result = 0 THEN
        DBMS_OUTPUT.PUT_LINE('[SUCCESS] Test 7: Operation Successful (Returned 0).');
    ELSE
        DBMS_OUTPUT.PUT_LINE('[FAIL]    Test 7: Expected 0 (Success), got error: ' || v_result);
    END IF;

    DBMS_OUTPUT.PUT_LINE('=== END OF TESTS ===');
END;
/