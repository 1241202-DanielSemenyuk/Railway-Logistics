SELECT
    loc.name        AS LOCOMOTIVENAME,
    loc.plateNumber AS PLATENUMBER,
    rsm.model       AS MODELNAME,
    lm.traction     AS TRACTIONPOWER,
    lm.power        AS POWER,
    d.length        AS LENGTH,
    CASE
        WHEN tl.plateNumber IS NOT NULL THEN 1
        ELSE 0
        END AS ISASSIGNED
FROM Locomotive loc
         JOIN RollingStock rs        ON rs.plateNumber = loc.plateNumber
         JOIN LocomotiveModel lm     ON lm.modelID = rs.modelID
         JOIN RollingStockModel rsm  ON rsm.modelID = rs.modelID
         LEFT JOIN Dimension d       ON d.dimensionID = rsm.dimensionID
         LEFT JOIN TrainLocomotive tl ON loc.plateNumber = tl.plateNumber;
