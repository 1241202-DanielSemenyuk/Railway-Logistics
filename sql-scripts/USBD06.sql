SELECT
    s.segmentID,
    s.segmentOrder,
    s.isElectric,
    s.maxWeight,
    s.numTracks,
    l.lineID,
    l.name AS lineName,
    g.gaugeID,
    g.gauge AS gaugeValue
FROM Segment s
         JOIN Line l ON s.lineID = l.lineID
         JOIN Gauge g ON l.gaugeID = g.gaugeID
WHERE g.gauge = 1688
ORDER BY l.lineID, s.segmentOrder;
