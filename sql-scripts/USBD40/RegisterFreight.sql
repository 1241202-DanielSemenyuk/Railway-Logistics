CREATE OR REPLACE PROCEDURE prcRegisterFreight (
    pFreightID   IN NUMBER,
    pOrigin      IN NUMBER,
    pDestination IN NUMBER,
    pFreightType IN NUMBER,
    pNumWagons   IN NUMBER
) IS
    -- List to hold selected wagons (needed to be done because of trigger mutating error)
    TYPE tWagonList IS TABLE OF Wagon.plateNumber%TYPE;
    vWagons tWagonList;
BEGIN
    -- Registar o freight
    INSERT INTO Freight (
        freightID,
        origin,
        destination,
        creationDate,
        freightType
    ) VALUES (
                 pFreightID,
                 pOrigin,
                 pDestination,
                 SYSDATE,
                 pFreightType
             );

    -- Get available wagons matching the freight type at the origin facility
    SELECT w.plateNumber
        BULK COLLECT INTO vWagons
    FROM Wagon w
             JOIN RollingStock rs ON rs.plateNumber = w.plateNumber
             JOIN WagonModel wm  ON wm.modelID = rs.modelID
    WHERE wm.wagonTypeID = pFreightType
      AND rs.homeFacilityID = pOrigin
        FETCH FIRST pNumWagons ROWS ONLY;

    -- Check if there are enough wagons at given origin
    IF vWagons.COUNT < pNumWagons THEN
        RAISE_APPLICATION_ERROR(-20001, 'There are not enough available wagons for the requested freight.');
    END IF;

    -- Associate the selected wagons with the freight
    FOR i IN 1 .. vWagons.COUNT LOOP
            INSERT INTO WagonFreight (plateNumber, freightID)
            VALUES (vWagons(i), pFreightID);
        END LOOP;
END;

-- Anonymous block: success
DECLARE
    BEGIN
        prcRegisterFreight(
                pFreightID   => 3001,
                pOrigin      => 50,
                pDestination => 2,
                pFreightType => 1,
                pNumWagons   => 1
        );

        COMMIT;
        DBMS_OUTPUT.PUT_LINE('Freight registered successfully.');

    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
    END;

-- Anonymous block: not enough wagons
DECLARE
BEGIN
    prcRegisterFreight(
            pFreightID   => 3002,
            pOrigin      => 10,
            pDestination => 20,
            pFreightType => 1,
            pNumWagons   => 999
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Freight registered successfully.');

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;

-- Anonymous block: duplicate freight ID
DECLARE
BEGIN
    prcRegisterFreight(
            pFreightID   => 3001, -- já existe
            pOrigin      => 10,
            pDestination => 20,
            pFreightType => 1,
            pNumWagons   => 1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Freight duplicated successfully.');

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;

-- Anonymous block: origin facility does not exist
DECLARE
BEGIN
    prcRegisterFreight(
            pFreightID   => 3003,
            pOrigin      => 9999,
            pDestination => 20,
            pFreightType => 1,
            pNumWagons   => 1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Freight registered successfully.');

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;

-- Anonymous block: destination facility does not exist
DECLARE
BEGIN
    prcRegisterFreight(
            pFreightID   => 3005,
            pOrigin      => 10,
            pDestination => 9999,
            pFreightType => 1,
            pNumWagons   => 1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Freight registered successfully.');

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error : ' || SQLERRM);
END;

-- Anonymous block: freight type does not exist
DECLARE
BEGIN
    prcRegisterFreight(
            pFreightID   => 3004,
            pOrigin      => 10,
            pDestination => 20,
            pFreightType => 999,
            pNumWagons   => 1
    );

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Freight registered successfully.');

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;