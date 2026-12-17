CREATE OR REPLACE FUNCTION get_all_locomotives
RETURN SYS_REFCURSOR IS
    v_cursor SYS_REFCURSOR;
BEGIN
OPEN v_cursor FOR
SELECT
    rsm.modelID,
    rsm.model,
    rsm.weight,
    rsm.maxSpeed,
    m.name AS maker,
    dim.length,
    dim.height,
    dim.width,
    lm.power,
    lm.traction,
    lm.operationalSpeed,
    b.BOGIESNUM,
    b.BOGIESCONFIGURATION,
    CASE
        WHEN elm.modelID IS NOT NULL THEN 'Electric'
        WHEN dlm.modelID IS NOT NULL THEN 'Diesel'
        ELSE 'Unknown'
        END AS locomotive_type,
    elm.voltage,
    elm.frequency,
    dlm.fuelCapacity,

    get_model_gauges(rsm.modelID) AS gauge

FROM RollingStockModel rsm
         JOIN Bogies b ON rsm.bogiesID = b.BOGIESID
         JOIN Maker m ON rsm.makerID = m.makerID
         JOIN Dimension dim ON rsm.dimensionID = dim.dimensionID
         JOIN LocomotiveModel lm ON rsm.modelID = lm.modelID
         LEFT JOIN ElectricLocomotiveModel elm ON lm.modelID = elm.modelID
         LEFT JOIN DieselLocomotiveModel dlm ON lm.modelID = dlm.modelID
ORDER BY rsm.modelID ASC;

RETURN v_cursor;
END;
/