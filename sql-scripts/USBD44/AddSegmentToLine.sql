CREATE OR REPLACE PROCEDURE prcAddSegmentToLine (
    pSegmentID     IN NUMBER,
    pSegmentOrder  IN NUMBER,
    pLineID        IN NUMBER,
    pIsElectric    IN CHAR,
    pMaxWeight     IN NUMBER,
    pNumTracks     IN NUMBER,
    pLength        IN NUMBER,

    -- Optional siding
    pHasSiding     IN CHAR DEFAULT 'N',
    pSidingID      IN NUMBER DEFAULT NULL,
    pSidingPos     IN NUMBER DEFAULT NULL,
    pSidingLength  IN NUMBER DEFAULT NULL
) AS

    vCount NUMBER;
    exLineNotFound           EXCEPTION;
    exSegmentAlreadyExists  EXCEPTION;
    exSegmentOrderExists    EXCEPTION;
    exInvalidSidingData     EXCEPTION;
BEGIN
    -- Check if line exists
    SELECT COUNT(*)
    INTO vCount
    FROM Line
    WHERE lineID = pLineID;

    IF vCount = 0 THEN
        RAISE exLineNotFound;
    END IF;

    -- Check if segmentID already exists
    SELECT COUNT(*)
    INTO vCount
    FROM Segment
    WHERE segmentID = pSegmentID;

    IF vCount > 0 THEN
        RAISE exSegmentAlreadyExists;
    END IF;

    -- Check if segment order already exists for this line
    SELECT COUNT(*)
    INTO vCount
    FROM Segment
    WHERE lineID = pLineID
      AND segmentOrder = pSegmentOrder;

    IF vCount > 0 THEN
        RAISE exSegmentOrderExists;
    END IF;

    -- Insert segment
    INSERT INTO Segment (segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length)
    VALUES (pSegmentID,pSegmentOrder,pLineID,pIsElectric,pMaxWeight,pNumTracks,pLength);

    -- Insert siding if applicable
    IF pHasSiding = 'Y' THEN
        IF pSidingID IS NULL
            OR pSidingPos IS NULL
            OR pSidingLength IS NULL THEN
            RAISE exInvalidSidingData;
        END IF;

        INSERT INTO Siding (sidingID, sidingPosition,sidingLength,segmentID)
        VALUES (pSidingID,pSidingPos,pSidingLength,pSegmentID);
    END IF;

EXCEPTION
    WHEN exLineNotFound THEN
        RAISE_APPLICATION_ERROR(-20201, 'LINE DOES NOT EXIST');

    WHEN exSegmentAlreadyExists THEN
        RAISE_APPLICATION_ERROR(-20202, 'SEGMENT ALREADY EXISTS');

    WHEN exSegmentOrderExists THEN
        RAISE_APPLICATION_ERROR(-20203, 'SEGMENT ORDER ALREADY EXISTS FOR THIS LINE');

    WHEN exInvalidSidingData THEN
        RAISE_APPLICATION_ERROR(-20204, 'INVALID OR INCOMPLETE SIDING DATA');

    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(
                -20299,
                'ERROR WHILE ADDING SEGMENT: ' || SQLERRM
        );
END;
/

--Anonymous block successful insertion (no siding)

DECLARE
BEGIN
    prcAddSegmentToLine(
    202,4,1,'1',
    5000,2,1000);
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment successfully registered (no siding).');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

-- Anonymous block successful insertion (has siding)

DECLARE
BEGIN
    prcAddSegmentToLine(
            201,3,1,'1',4500,
            1,1200,'Y',300,400,300
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment successfully registered (with siding).');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block: Segment already exists
DECLARE
BEGIN
    prcAddSegmentToLine(
            200,3,1,'1',
            5000,2,900
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment registered again.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/

--Anonymous block non-existent line

DECLARE
BEGIN
    prcAddSegmentToLine(
            205,1,9999,'1',
            5000,2,1000
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/


-- Anonymous block: Segment order already exists in line

DECLARE
BEGIN
    prcAddSegmentToLine(
            207,1,1,'0',
            4000,1,800
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/


-- Anonymous block Invalid Siding Data
DECLARE
BEGIN
    prcAddSegmentToLine(
            209,4,1,'1',
            5000,2,1000,'Y',
            NULL,200,300
    );
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('Segment registered.');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/
