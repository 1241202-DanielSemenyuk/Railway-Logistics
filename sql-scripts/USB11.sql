SELECT
    w.plateNumber AS wagon_number,
    wt.name AS wagon_type,
    g.gauge AS gauge_value
FROM Wagon w
         JOIN RollingStock rs
              ON w.plateNumber = rs.plateNumber
         JOIN WagonModel wm
              ON rs.modelID = wm.modelID
         JOIN WagonType wt
              ON wm.wagonTypeID = wt.wagonTypeID
         JOIN ModelGauge mg
              ON wm.modelID = mg.modelID
         JOIN Gauge g
              ON mg.gaugeID = g.gaugeID
WHERE g.gauge = 1688
ORDER BY wt.name;
