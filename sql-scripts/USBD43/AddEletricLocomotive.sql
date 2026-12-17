CREATE OR REPLACE PROCEDURE prcAddElectricLocomotiveModel (
    pModelID            IN NUMBER,
    pModelName          IN VARCHAR2,
    pMakerID            IN NUMBER,
    pDimensionID        IN NUMBER,
    pBogiesID           IN NUMBER,
    pWeight             IN NUMBER,
    pMaxSpeed           IN NUMBER,

    -- Locomotive model
    pPower              IN NUMBER,
    pTraction           IN NUMBER,
    pOperationalSpeed   IN NUMBER,

    -- Electric-specific
    pVoltage            IN NUMBER,
    pFrequency          IN NUMBER,

    -- Gauge
    pGaugeID            IN NUMBER
) AS
    vCount NUMBER;

    ex_model_exists        EXCEPTION;
    ex_maker_not_found     EXCEPTION;
    ex_dimension_not_found EXCEPTION;
    ex_bogies_not_found    EXCEPTION;
    ex_gauge_not_found     EXCEPTION;
    ex_model_name_exists   EXCEPTION;
BEGIN


    -- Model already exists
    SELECT COUNT(*) INTO vCount
    FROM RollingStockModel
    WHERE modelID = pModelID;

    IF vCount > 0 THEN
        RAISE ex_model_exists;
    END IF;

    -- Maker exists
    SELECT COUNT(*) INTO vCount FROM Maker WHERE makerID = pMakerID;
    IF vCount = 0 THEN
        RAISE ex_maker_not_found;
    END IF;

    -- Dimension exists
    SELECT COUNT(*) INTO vCount FROM Dimension WHERE dimensionID = pDimensionID;
    IF vCount = 0 THEN
        RAISE ex_dimension_not_found;
    END IF;

    -- Bogies exists
    SELECT COUNT(*) INTO vCount FROM Bogies WHERE bogiesID = pBogiesID;
    IF vCount = 0 THEN
        RAISE ex_bogies_not_found;
    END IF;

    -- Gauge exists
    SELECT COUNT(*) INTO vCount FROM Gauge WHERE gaugeID = pGaugeID;
    IF vCount = 0 THEN
        RAISE ex_gauge_not_found;
    END IF;

    -- Model Name exists
    SELECT COUNT(*)
    INTO vCount
    FROM RollingStockModel
    WHERE regex(model) = regex(pModelName);

    IF vCount > 0 THEN
        RAISE ex_model_name_exists;
    END IF;

    -- RollingStockModel
    INSERT INTO RollingStockModel (modelID, makerID, dimensionID, model,weight, maxSpeed, bogiesID)
    VALUES (pModelID, pMakerID, pDimensionID, pModelName,
            pWeight, pMaxSpeed, pBogiesID);

    -- LocomotiveModel
    INSERT INTO LocomotiveModel (modelID, operationalSpeed, traction, power)
    VALUES (pModelID, pOperationalSpeed, pTraction, pPower);

    -- ElectricLocomotiveModel
    INSERT INTO ElectricLocomotiveModel (modelID, voltage, frequency)
    VALUES (pModelID, pVoltage, pFrequency);

    -- ModelGauge
    INSERT INTO ModelGauge (modelID, gaugeID)
    VALUES (pModelID, pGaugeID);

EXCEPTION
    WHEN ex_model_exists THEN
        RAISE_APPLICATION_ERROR(-20301, 'MODEL ID ALREADY EXISTS');

    WHEN ex_maker_not_found THEN
        RAISE_APPLICATION_ERROR(-20302, 'MAKER DOES NOT EXIST');

    WHEN ex_dimension_not_found THEN
        RAISE_APPLICATION_ERROR(-20303, 'DIMENSION DOES NOT EXIST');

    WHEN ex_bogies_not_found THEN
        RAISE_APPLICATION_ERROR(-20304, 'BOGIES DO NOT EXIST');

    WHEN ex_gauge_not_found THEN
        RAISE_APPLICATION_ERROR(-20305, 'GAUGE DOES NOT EXIST');
    WHEN ex_model_name_exists THEN
        RAISE_APPLICATION_ERROR(-20306, 'MODEL NAME ALREADY TAKEN');

    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(
                -20399,
                'ERROR WHILE ADDING ELECTRIC LOCOMOTIVE MODEL: ' || SQLERRM
        );
END;
/

--Anonymous block 1: Successful insertion
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9001,                   -- pModelID
            'LocomotivaElétrica',           -- pModelName
            1,                      -- pMakerID
            1,                      -- pDimensionID
            1,                      -- pBogiesID
            90,                     -- pWeight
            200,                    -- pMaxSpeed
            6400,                   -- pPower
            320,                    -- pTraction
            160,                    -- pOperationalSpeed
            25000,                  -- pVoltage
            50,                     -- pFrequency
            1                       -- pGaugeID
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Electric locomotive model successfully registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/


--Anonymous block 2: Duplicate ID
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            1,
            'Duplicate ID Test',
            1,
            1,
            1,
            85,
            180,
            6000,
            300,
            140,
            25000,
            50,
            1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block 3: Duplicate ModelName already Exists
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9002,
            '  eurosprinter  ',
            1,
            1,
            1,
            88,
            220,
            6400,
            320,
            160,
            25000,
            50,
            1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block 4: Invalid Maker

DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9002,
            'Invalid Maker Test',
            99,
            1,
            1,
            85,
            180,
            6000,
            300,
            140,
            25000,
            50,
            1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block 5: Invalid Dimension ID
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9003,
            'Invalid Dimension Test',
            1,
            99,
            1,
            85,
            180,
            6000,
            300,
            140,
            25000,
            50,
            1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block 6: Invalid Bogies
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9004,
            'Invalid Bogies Test',
            1,
            1,
            99,
            85,
            180,
            6000,
            300,
            140,
            25000,
            50,
            1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block 7: Duplicate ID
DECLARE
BEGIN
    prcAddElectricLocomotiveModel(
            9005,
            'Invalid Gauge Test',
            1,
            1,
            1,
            85,
            180,
            6000,
            300,
            140,
            25000,
            50,
            99
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Model inserted.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/