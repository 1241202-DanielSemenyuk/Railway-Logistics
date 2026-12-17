CREATE OR REPLACE PROCEDURE prcRegisterNewWagon (
    pPlateNumber IN VARCHAR2,
    pModelID IN NUMBER,
    pTrainOperatorVat IN VARCHAR2,
    pServiceDate IN DATE,
    pHomeFacilityID IN NUMBER
) AS
    vCount NUMBER;
    exWagonAlreadyExists EXCEPTION;
    exModelNotFound EXCEPTION;
    exOperatorNotFound EXCEPTION;
    exFacilityNotFound EXCEPTION;
    exModelHasNoGauge EXCEPTION;

BEGIN

    --Check if wagon already exists

    SELECT COUNT(*) INTO vCount
    FROM RollingStock
    WHERE  regex(PLATENUMBER) = regex(pPlateNumber);

    IF vCount > 0 THEN
        RAISE exWagonAlreadyExists;
    END IF;

    --Check if model exists
    SELECT COUNT(*) INTO vCount
    FROM RollingStockModel
    WHERE modelID = pModelID;

    IF vCount = 0 THEN
        RAISE exModelNotFound;
    END IF;

    --Check if TrainOperatorExists

    SELECT COUNT(*) INTO vCount
    FROM TrainOperator
    WHERE vat = pTrainOperatorVat;

    IF vCount = 0 THEN
        RAISE exOperatorNotFound;
    END IF;

    --Check if HomeFacilityExists
    SELECT COUNT(*) INTO vCount
    FROM Facility
    WHERE facilityID = pHomeFacilityID;

    IF vCount = 0 THEN
        RAISE exFacilityNotFound;
    END IF;

    -- Check if the model has at least one supported gauge registered
    SELECT COUNT(*)
    INTO vCount
    FROM ModelGauge
    WHERE modelID = pModelID;

    IF vCount = 0 THEN
        RAISE exModelHasNoGauge;
    END IF;

    --Insert into RollingStock
    INSERT INTO RollingStock (platenumber, modelid, trainoperatorvat, service, homefacilityid)
    VALUES (pPlateNumber,pModelID,pTrainOperatorVat,pServiceDate,pHomeFacilityID);

    --Insert into Wagon
    INSERT INTO Wagon(platenumber) VALUES (pPlateNumber);

EXCEPTION
    WHEN exWagonAlreadyExists THEN
        RAISE_APPLICATION_ERROR(-20101, 'WAGON WITH THIS PLATE NUMBER ALREADY EXISTS');

    WHEN exModelNotFound THEN
        RAISE_APPLICATION_ERROR(-20102, 'WAGON MODEL DOES NOT EXIST');

    WHEN exModelHasNoGauge THEN
        RAISE_APPLICATION_ERROR(-20103, 'WAGON MODEL HAS NO SUPPORTED GAUGES REGISTERED');

    WHEN exOperatorNotFound THEN
        RAISE_APPLICATION_ERROR(-20104, 'TRAIN OPERATOR DOES NOT EXIST');

    WHEN exFacilityNotFound THEN
        RAISE_APPLICATION_ERROR(-20105, 'HOME FACILITY DOES NOT EXIST');

    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(
                -20199,
                'ERROR WHILE REGISTERING WAGON: ' || SQLERRM
        );
END;

-- Anonymous Block : Successful Assignment
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-1236',
            1245,
            'PT509017800',
            SYSDATE,
            51
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon successfully registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

-- Anonymous Block: Wagon Already Exists
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-1235',
            1245,
            'PT509017800',
            SYSDATE,
            51
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon registered again.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

-- Anonymous Block: Non-Existent Model
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-9999',
            00000,
            'PT509017800',
            SYSDATE,
            3
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;

-- Anonymous Block: Model has no gauges associated with it
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-9999',
            1,
            'PT509017800',
            SYSDATE,
            3
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;

-- Anonymous Block: Non-Existent TrainOperator
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-0000',
            1245,
            'PT123456789',
            SYSDATE,
            51
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon registered again.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

-- Anonymous Block: Non-Existent Home Facility
DECLARE
BEGIN
    prcRegisterNewWagon(
            'WGN-0000',
            1245,
            'PT509017800',
            SYSDATE,
            52
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Wagon registered again.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/


