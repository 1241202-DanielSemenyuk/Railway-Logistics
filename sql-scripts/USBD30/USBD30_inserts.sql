BEGIN
    -- 1. Promote Facilities to Stations
INSERT INTO Station(facilityID) VALUES (1); -- São Romão
INSERT INTO Station(facilityID) VALUES (2); -- Tamel
INSERT INTO Station(facilityID) VALUES (3); -- Senhora das Dores
INSERT INTO Station(facilityID) VALUES (4); -- Lousado
INSERT INTO Station(facilityID) VALUES (5); -- Porto Campanhã

-- CASE A: SUCCESS (Has Silo, NO Warehouse) -> These will show up
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (1, 1);
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (4, 1);
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (5, 1);

-- CASE B: FAIL (Has Silo AND Warehouse) -> Will be hidden
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (2, 1);
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (2, 2);

-- CASE C: FAIL (Has Warehouse only) -> Will be hidden
INSERT INTO BuildingTypeStation(facilityID, buildingTypeID) VALUES (3, 2);

END;
/