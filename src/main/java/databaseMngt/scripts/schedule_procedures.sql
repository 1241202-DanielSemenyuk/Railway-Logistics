CREATE OR REPLACE PROCEDURE save_path(
        p_train_id IN INT,
        p_line_id IN INT,
        p_seq_order IN INT,
        p_arrival IN TIMESTAMP,
        p_departure IN TIMESTAMP
    ) AS BEGIN
INSERT INTO Path (
        trainID,
        lineID,
        sequenceOrder,
        arrivalTime,
        departureTime
    )
VALUES (
        p_train_id,
        p_line_id,
        p_seq_order,
        p_arrival,
        p_departure
    );
END;
/
CREATE OR REPLACE PROCEDURE save_path_departure(
        p_train_id IN INT,
        p_facility_id IN INT,
        p_departure_time IN TIMESTAMP
    ) AS BEGIN
INSERT INTO PathDeparture (trainID, facilityID, departureTime)
VALUES (p_train_id, p_facility_id, p_departure_time);
END;
/