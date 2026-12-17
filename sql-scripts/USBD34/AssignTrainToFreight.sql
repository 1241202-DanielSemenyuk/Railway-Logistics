CREATE OR REPLACE PROCEDURE prcAssignFreightToTrain (
    pFreightID IN NUMBER,
    pTrainID   IN NUMBER
) IS
    vCount NUMBER;
    exFreightAlreadyAssigned EXCEPTION;
    exFreightNotFound EXCEPTION;
    exTrainNotFound EXCEPTION;
    exFreightHasNoWagons EXCEPTION;
BEGIN
    -- Check if freight exists
    SELECT COUNT(*) INTO vCount FROM Freight WHERE freightID = pFreightID;
    IF vCount = 0 THEN
        RAISE exFreightNotFound;
    END IF;

    -- Check if freight has wagons
    SELECT COUNT(*) INTO vCount FROM WagonFreight WHERE freightID = pFreightID;
    IF vCount = 0 THEN
        RAISE exFreightHasNoWagons;
    END IF;

    -- Check if train exists
    SELECT COUNT(*) INTO vCount FROM Train WHERE trainID = pTrainID;
    IF vCount = 0 THEN
        RAISE exTrainNotFound;
    END IF;

    -- Check if freight already assigned
    SELECT COUNT(*) INTO vCount FROM TrainFreight WHERE freightID = pFreightID;
    IF vCount > 0 THEN
        RAISE exFreightAlreadyAssigned;
    END IF;

    -- Associate freight with train
    INSERT INTO TrainFreight (freightID, trainID)
    VALUES (pFreightID, pTrainID);

EXCEPTION
    WHEN exFreightNotFound THEN
        RAISE_APPLICATION_ERROR(-20003,'Freight does not exist');

    WHEN exFreightHasNoWagons THEN
        RAISE_APPLICATION_ERROR(-20006,'Freight has no wagons associated');

    WHEN exTrainNotFound THEN
        RAISE_APPLICATION_ERROR(-20004,'Train does not exist');

    WHEN exFreightAlreadyAssigned THEN
        RAISE_APPLICATION_ERROR(-20005,'Freight is already associated with a train');

    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(-20008,'Error while assigning freight to train: ' || SQLERRM);
END;

-- Anonymous Block : Successful Assignment
DECLARE
    BEGIN
        prcAssignFreightToTrain(3001, 5435);
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('Freight 3001 successfully assigned to Train 5.');
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
    END;

-- Anonymous Block : Freight Already Assigned
DECLARE
    BEGIN
        prcAssignFreightToTrain(2001, 5421);
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('Freight 2 successfully assigned to Train 5 again.');
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
    END;

-- Anonymous Block : Non-Existent Freight
DECLARE
    BEGIN
        prcAssignFreightToTrain(999, 5421);
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('Freight 999 successfully assigned to Train 5.');
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
    END;

-- Anonymous Block : Non-Existent Train
DECLARE
    BEGIN
        prcAssignFreightToTrain(2001, 999);
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('Freight 2 successfully assigned to Train 999.');
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
    END;
