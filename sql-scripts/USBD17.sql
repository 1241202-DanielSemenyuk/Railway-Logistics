SELECT
    s.isElectric,
    ROUND(AVG(d.length), 2) AS avgSegmentLength --Calculate the average length of segments for electric and non-electric vehicles
FROM
    Segment s
JOIN
    Dimension d ON s.dimensionID = d.dimensionID --Get the segments that match the dimension
GROUP BY
    s.isElectric; --Group the results by whether the segment is electric or not