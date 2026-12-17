SELECT
    ws.plateNumber     AS PLATENUMBER,
    rsm.modelID        AS MODELID,
    rsm.model          AS MODELNAME,
    wm.wagonTypeID     AS GOODTYPEID,
    wm.payload         AS PAYLOADCAPACITY,
    d.length           AS LENGTH,
    rsm.weight         AS WEIGHT,
    ws.homeFacilityID  AS HOMEFACILITYID,
    CASE
        WHEN wf.plateNumber IS NOT NULL THEN 1
        ELSE 0
        END AS ISASSIGNED
FROM Wagon w
         JOIN RollingStock ws
              ON w.plateNumber = ws.plateNumber
         JOIN RollingStockModel rsm
              ON ws.modelID = rsm.modelID
         JOIN WagonModel wm
              ON rsm.modelID = wm.modelID
         JOIN Dimension d
              ON rsm.dimensionID = d.dimensionID
         LEFT JOIN WagonFreight wf
                   ON ws.plateNumber = wf.plateNumber;