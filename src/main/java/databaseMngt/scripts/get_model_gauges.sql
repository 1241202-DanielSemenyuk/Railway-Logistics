CREATE OR REPLACE FUNCTION get_model_gauges(p_modelID IN NUMBER)
RETURN SYS_REFCURSOR IS
    v_cursor SYS_REFCURSOR;
BEGIN
OPEN v_cursor FOR
SELECT g.gauge
FROM Gauge g
         JOIN ModelGauge mg ON g.gaugeID = mg.gaugeID
WHERE mg.modelID = p_modelID;

RETURN v_cursor;
END;
/