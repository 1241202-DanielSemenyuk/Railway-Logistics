CREATE OR REPLACE PROCEDURE create_freight_simple(
    p_freightID   IN Freight.freightID%TYPE,
    p_origin      IN Freight.origin%TYPE,
    p_destination IN Freight.destination%TYPE,
    p_freightType IN Freight.freightType%TYPE
)
    IS
BEGIN
    INSERT INTO Freight (freightID, origin, destination, creationDate, freightType)
    VALUES (p_freightID, p_origin, p_destination, SYSDATE, p_freightType);

    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(-20050, 'Error creating freight: ' || SQLERRM);
END create_freight_simple;
/
