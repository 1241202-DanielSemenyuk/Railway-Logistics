-- Company

INSERT INTO Company(vat, name, shortname) VALUES ('PT503933813','Infraestruturas de Portugal, SA','IP');
INSERT INTO Company(vat,name,shortName) VALUES ('PT509017800','Medway - Operador Ferroviário de Mercadorias, S.A','Medway');
INSERT INTO Company(vat,name,shortName) VALUES ('PT507832388','Captrain Portugal S.A.','Captrain');

-- Owner

INSERT INTO Owner(vat) VALUES ('PT503933813');

--Train Operator

INSERT INTO TrainOperator(vat) VALUES ('PT509017800');
INSERT INTO TrainOperator(vat) VALUES ('PT507832388');

--Gauge

INSERT INTO Gauge(gaugeID, gauge, name) VALUES (1,1668,'Bitola Portuguesa 1');
INSERT INTO Gauge(gaugeID,gauge,name) VALUES (2,1435,'Bitola Europeia');
/
--Facility

INSERT INTO Facility(facilityID, name) VALUES (1,'São Romão');
INSERT INTO Facility(facilityID, name) VALUES (2,'Tamel');
INSERT INTO Facility(facilityID, name) VALUES (3,'Senhora das Dores');
INSERT INTO Facility(facilityID, name) VALUES (4,'Lousado');
INSERT INTO Facility(facilityID, name) VALUES (5,'Porto Campanhã');
INSERT INTO Facility(facilityID, name) VALUES (6,'Leandro');
INSERT INTO Facility(facilityID, name) VALUES (7,'Porto São Bento');
INSERT INTO Facility(facilityID, name) VALUES (8,'Barcelos');
INSERT INTO Facility(facilityID, name) VALUES (9,'Vila Nova da Cerveira');
INSERT INTO Facility(facilityID, name) VALUES (10,'Midões');
INSERT INTO Facility(facilityID, name) VALUES (11,'Valença');
INSERT INTO Facility(facilityID, name) VALUES (12,'Darque');
INSERT INTO Facility(facilityID, name) VALUES (13,'Contumil');
INSERT INTO Facility(facilityID, name) VALUES (14,'Ermesinde');
INSERT INTO Facility(facilityID, name) VALUES (15,'São Frutuoso');
INSERT INTO Facility(facilityID, name) VALUES (16,'São Pedro da Torre');
INSERT INTO Facility(facilityID, name) VALUES (17,'Viana do Castelo');
INSERT INTO Facility(facilityID, name) VALUES (18,'Famalicão');
INSERT INTO Facility(facilityID, name) VALUES (19,'Barroselas');
INSERT INTO Facility(facilityID, name) VALUES (20,'Nine');
INSERT INTO Facility(facilityID, name) VALUES (21,'Caminha');
INSERT INTO Facility(facilityID, name) VALUES (22,'Carvalha');
INSERT INTO Facility(facilityID, name) VALUES (23,'Carreço');
INSERT INTO Facility(facilityID, name) VALUES (30,'Braga');
INSERT INTO Facility(facilityID, name) VALUES (31,'Manzagão');
INSERT INTO Facility(facilityID, name) VALUES (32,'Cerqueiral');
INSERT INTO Facility(facilityID, name) VALUES (33,'Gemieira');
INSERT INTO Facility(facilityID, name) VALUES (35,'Paredes de Coura');
INSERT INTO Facility(facilityID, name) VALUES (43,'São Gemil');
INSERT INTO Facility(facilityID, name) VALUES (45,'São Mamede de Infesta');
INSERT INTO Facility(facilityID, name) VALUES (48,'Leça do Balio');
INSERT INTO Facility(facilityID, name) VALUES (50,'Leixões');
INSERT INTO Facility(facilityID, name) VALUES (51,'Cete');
/

--Line
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (1,'PT503933813',1,'Ramal São Bento - Campanhã',7,5);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (2,'PT503933813',1,'Ramal Campanhã - Contumil',5,13);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (3,'PT503933813',1,'Ramal Contumil - Nine',13,20);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (4,'PT503933813',1,'Ramal Nine - Barcelos',20,8);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (5,'PT503933813',1,'Ramal Barcelos - Darque',8,12);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (6,'PT503933813',1,'Ramal Darque - Viana do Castelo',12,17);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (7,'PT503933813',1,'Ramal Viana do Castelo - Caminha',17,21);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (8,'PT503933813',1,'Ramal Caminha - São Pedro da Torre',21,16);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (9,'PT503933813',1,'Ramal São Pedro da Torre - Valença',16,11);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (21,'PT503933813',1,'Ramal Contumil - São Gemil',13,43);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (22,'PT503933813',1,'Ramal São Gemil - São Mamede de Infesta',43,45);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (23,'PT503933813',1,'Ramal São Mamede de Infesta - Leça do Balio',45,48);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (24,'PT503933813',1,'Ramal Leça do Balio - Leixões',48,50);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (30,'PT503933813',1,'Ramal Braga',31,30);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (31,'PT503933813',1,'Ramal Nine - Manzagão',20,31);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (32,'PT503933813',1,'Ramal Manzagão - Cerqueiral',31,32);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (35,'PT503933813',1,'Ramal Cerqueiral - Gemieira',32,33);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (36,'PT503933813',1,'Ramal Gemieira - Paredes de Coura',33,35);
INSERT INTO Line(lineID, ownerVAT, gaugeID, name, startFacilityID, endFacilityID) VALUES (37,'PT503933813',1,'Ramal Paredes de Coura - Valença',35,11);
/
--Dimension
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (1,3,19.2,4.375);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (2,3.062,19.084,4.31);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (3,3,23.02,4.264);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (4,3.072,17.240,4.270);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (5,3.120,9.640,4.1655);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (6,3.180,21.700,4.170);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (7,3.104,14.040,2.535);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (8,2.850,13.860,1.060);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (9,2.950,18.116,1.030);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (10,2.950,13.800,4.226);
INSERT INTO Dimension(dimensionID,width,length,height) VALUES (11,2.842,14.020,3.300);
/

--Bogies

INSERT INTO Bogies(bogiesID,bogiesNum,bogiesConfiguration) VALUES (1,2,'Bo-Bo');
INSERT INTO Bogies(bogiesID,bogiesNum,bogiesConfiguration) VALUES (2,3,'Co-Co');
INSERT INTO Bogies(bogiesID,bogiesNum,bogiesConfiguration) VALUES (3,2,'Duplo');
INSERT INTO Bogies(bogiesID,bogiesNum,bogiesConfiguration) VALUES (4,2,'Simples');


--Maker

INSERT INTO Maker(makerID,name) VALUES (1,'Siemens');
INSERT INTO Maker(makerID,name) VALUES (2,'Sorefame-Alsthom');
INSERT INTO Maker(makerID,name) VALUES (3,'Stadler');
INSERT INTO Maker(makerID,name) VALUES (4,'Metalsines');
INSERT INTO Maker(makerID,name) VALUES (5,'Equimetal');
INSERT INTO Maker(makerID,name) VALUES (6,'Sepsa Cometna');
INSERT INTO Maker(makerID,name) VALUES (7,'Emef');
INSERT INTO Maker(makerID,name) VALUES (8,'Simmering');
/


--RollingStockModel

INSERT INTO RollingStockModel(modelID,makerID,dimensionID,model,weight,maxSpeed,bogiesID) VALUES (1,1,1,'Eurosprinter',87,220,1);
INSERT INTO RollingStockModel(modelID,makerID,dimensionID,model,weight,maxSpeed,bogiesID) VALUES (2,2,2,'CP 1900',117,100,2);
INSERT INTO RollingStockModel(modelID,makerID,dimensionID,model,weight,maxSpeed,bogiesID) VALUES (3,3,3,'E4000',124,120,2);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1245, 1, 1, 'Tadgs 32 94 082 3', 24, 120, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1278, 2, 2, 'Tdgs 41 94 074 1', 13.8, 100, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1323, 3, 3, 'Gabs 81 94 181 1', 29.8, 100, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1104, 1, 4, 'Regmms 32 94 356 3', 21.2, 120, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (985, 1, 5, 'Lgs 22 94 441 6', 11.9, 120, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (987, 4, 6, 'Sgnss 12 94 455 2', 21.6, 120, 1);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1523, 2, 9, 'Zaes 81 94 789', 22.9, 120, 2);
INSERT INTO RollingStockModel(modelID, makerID, dimensionID, model, weight, maxSpeed, bogiesID) VALUES (1212, 5, 10, 'Kbs 41 94 333', 14.2, 100, 1);
/
--LocomotiveModel

INSERT INTO LocomotiveModel(modelID,operationalSpeed,traction,power) VALUES (1,70,300,5600);
INSERT INTO LocomotiveModel(modelID,operationalSpeed,traction,power) VALUES (2,42.5,396,1623);
INSERT INTO LocomotiveModel(modelID,operationalSpeed,traction,power) VALUES (3,100,400,3178);


--ElectricLocomotiveModel

INSERT INTO ElectricLocomotiveModel(modelID,frequency,voltage) VALUES (1,50,25);


--DieselLocomotiveModel

INSERT INTO DieselLocomotiveModel(modelID,fuelCapacity) VALUES (2,4882);
INSERT INTO DieselLocomotiveModel(modelID,fuelCapacity) VALUES (3,6700);
/
--WagonType

INSERT INTO WagonType(wagonTypeID,name) VALUES (1,'Cereal wagon');
INSERT INTO WagonType(wagonTypeID,name) VALUES (2,'Covered wagon with sliding door');
INSERT INTO WagonType(wagonTypeID,name) VALUES (3,'Container wagon (max 40 HC)');
INSERT INTO WagonType(wagonTypeID,name) VALUES (4,'Biodiesel wagon');
INSERT INTO WagonType(wagonTypeID,name) VALUES (5,'Wood wagon');
/
--WagonModel

-- WagonModel inserts matching updated RollingStockModel IDs
-- Tadgs 32 94 082 3
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1245, 56, 75, 24, 1);
-- Tdgs 41 94 074 1
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1278, 26.2, 38, 13.8, 1);
-- Gabs 81 94 181 1
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1323, 50.2, 110, 29.8, 2);
-- Regmms 32 94 356 3
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1104, 60.6, 76.3, 21.2, 3);
-- Lgs 22 94 441 6
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (985, 28.1, 76.3, 11.9, 3);
-- Sgnss 12 94 455 2 (gauge 1668)
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (987, 68.4, 76.3, 21.6, 3);
-- Zaes 81 94 788 (gauge 1668)
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1523, 57.1, 64.6, 22.9, 4);
-- Kbs 41 94 333
INSERT INTO WagonModel(modelID, payload, volume, tare, wagonTypeID) VALUES (1212, 25.8, 62.7, 14.2, 5);


--GoodType

INSERT INTO GoodType(goodTypeID, type) VALUES (1, 'Pen');
INSERT INTO GoodType(goodTypeID, type) VALUES (2, 'Car motors');
INSERT INTO GoodType(goodTypeID, type) VALUES (3, 'Car wheels');
/
--AllowedCargo

INSERT INTO AllowedCargo(goodTypeID, wagonTypeID) VALUES (1, 1);
INSERT INTO AllowedCargo(goodTypeID, wagonTypeID) VALUES (1, 2);
INSERT INTO AllowedCargo(goodTypeID, wagonTypeID) VALUES (1, 3);


--BuildingType

INSERT INTO BuildingType(buildingTypeID, name) VALUES (1, 'Grain Silo');
INSERT INTO BuildingType(buildingTypeID, name) VALUES (2, 'Warehouse');
INSERT INTO BuildingType(buildingTypeID, name) VALUES (3, 'Refrigerated Area');
/
--Station
INSERT INTO Station(facilityID) VALUES (1);
INSERT INTO Station(facilityID) VALUES (2);
INSERT INTO Station(facilityID) VALUES (3);
INSERT INTO Station(facilityID) VALUES (4);
INSERT INTO Station(facilityID) VALUES (6);
INSERT INTO Station(facilityID) VALUES (7);
INSERT INTO Station(facilityID) VALUES (8);
INSERT INTO Station(facilityID) VALUES (9);
INSERT INTO Station(facilityID) VALUES (10);
INSERT INTO Station(facilityID) VALUES (12);
INSERT INTO Station(facilityID) VALUES (13);
INSERT INTO Station(facilityID) VALUES (15);
INSERT INTO Station(facilityID) VALUES (16);
INSERT INTO Station(facilityID) VALUES (17);
INSERT INTO Station(facilityID) VALUES (18);
INSERT INTO Station(facilityID) VALUES (19);
INSERT INTO Station(facilityID) VALUES (21);
INSERT INTO Station(facilityID) VALUES (22);
INSERT INTO Station(facilityID) VALUES (23);
INSERT INTO Station(facilityID) VALUES (30);
INSERT INTO Station(facilityID) VALUES (31);
INSERT INTO Station(facilityID) VALUES (32);
INSERT INTO Station(facilityID) VALUES (33);
INSERT INTO Station(facilityID) VALUES (35);
INSERT INTO Station(facilityID) VALUES (43);
INSERT INTO Station(facilityID) VALUES (45);
INSERT INTO Station(facilityID) VALUES (48);
/
INSERT INTO Station(facilityID) VALUES (20);
INSERT INTO Station(facilityID) VALUES (5);
INSERT INTO Station(facilityID) VALUES (11);
INSERT INTO Station(facilityID) VALUES (14);

--Terminal
INSERT INTO Terminal(facilityID,isIntermodal) VALUES (20,1);
INSERT INTO Terminal(facilityID,isIntermodal) VALUES (5,1);
INSERT INTO Terminal(facilityID,isIntermodal) VALUES (11,0);
INSERT INTO Terminal(facilityID,isIntermodal) VALUES (14,1);

--FreightYard

INSERT INTO FreightYard(facilityID) VALUES (50);
/
--BuildingTypeStation

INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (2,1);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (3,1);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (1,2);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (2,3);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (3,3);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (2,4);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (1,6);
INSERT INTO BuildingTypeStation(buildingTypeID, facilityID) VALUES (2,6);

--Train

INSERT INTO Train(trainID,operatorVat,maxLength,scheduledStart) VALUES (5421,'PT509017800',750,DATE '2025-10-03');
INSERT INTO Train(trainID,operatorVat,maxLength,scheduledStart) VALUES (5435,'PT509017800',750,DATE '2025-10-03');
INSERT INTO Train(trainID,operatorVat,maxLength,scheduledStart) VALUES (5437,'PT509017800',750,DATE '2025-10-06');
/
--Path
--Train 5421 Planned
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1001,1,5421,'1',50,TIMESTAMP '2025-10-03 09:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1002,2,5421,'1',48,TIMESTAMP '2025-10-03 10:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1003,3,5421,'1',45,TIMESTAMP '2025-10-03 10:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1004,4,5421,'1',43,TIMESTAMP '2025-10-03 10:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1005,5,5421,'1',13,TIMESTAMP '2025-10-03 11:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1006,6,5421,'1',20,TIMESTAMP '2025-10-03 11:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1007,7,5421,'1',8,TIMESTAMP '2025-10-03 11:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1008,8,5421,'1',12,TIMESTAMP '2025-10-03 12:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1009,9,5421,'1',17,TIMESTAMP '2025-10-03 12:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1010,10,5421,'1',21,TIMESTAMP '2025-10-03 12:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1011,11,5421,'1',16,TIMESTAMP '2025-10-03 13:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (1012,12,5421,'1',11,TIMESTAMP '2025-10-03 13:25:00');
/

--Train 5435 Planned
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2001,1,5435,'1',11,TIMESTAMP '2025-10-03 18:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2002,2,5435,'1',16,TIMESTAMP '2025-10-03 18:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2003,3,5435,'1',21,TIMESTAMP '2025-10-03 18:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2004,4,5435,'1',17,TIMESTAMP '2025-10-03 19:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2005,5,5435,'1',12,TIMESTAMP '2025-10-03 19:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2006,6,5435,'1',8,TIMESTAMP '2025-10-03 19:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2007,7,5435,'1',20,TIMESTAMP '2025-10-03 20:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2008,8,5435,'1',13,TIMESTAMP '2025-10-03 20:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2009,9,5435,'1',43,TIMESTAMP '2025-10-03 20:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2010,10,5435,'1',45,TIMESTAMP '2025-10-03 21:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2011,11,5435,'1',48,TIMESTAMP '2025-10-03 21:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (2012,12,5435,'1',50,TIMESTAMP '2025-10-03 21:40:00');
/
--Train 5437 Planned
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3001,1,5437,'1',11,TIMESTAMP '2025-10-06 10:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3002,2,5437,'1',16,TIMESTAMP '2025-10-06 10:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3003,3,5437,'1',21,TIMESTAMP '2025-10-06 10:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3004,4,5437,'1',17,TIMESTAMP '2025-10-06 11:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3005,5,5437,'1',12,TIMESTAMP '2025-10-06 11:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3006,6,5437,'1',8,TIMESTAMP '2025-10-06 11:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3007,7,5437,'1',20,TIMESTAMP '2025-10-06 12:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3008,8,5437,'1',13,TIMESTAMP '2025-10-06 12:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3009,9,5437,'1',43,TIMESTAMP '2025-10-06 12:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3010,10,5437,'1',45,TIMESTAMP '2025-10-06 13:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3011,11,5437,'1',48,TIMESTAMP '2025-10-06 13:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (3012,12,5437,'1',50,TIMESTAMP '2025-10-06 13:40:00');
/

INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4001,1,5421,'0',50,TIMESTAMP '2025-10-03 09:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4002,2,5421,'0',48,TIMESTAMP '2025-10-03 10:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4003,3,5421,'0',45,TIMESTAMP '2025-10-03 10:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4004,4,5421,'0',43,TIMESTAMP '2025-10-03 10:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4005,5,5421,'0',13,TIMESTAMP '2025-10-03 11:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4006,6,5421,'0',20,TIMESTAMP '2025-10-03 11:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4007,7,5421,'0',8,TIMESTAMP '2025-10-03 11:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4008,8,5421,'0',12,TIMESTAMP '2025-10-03 12:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4009,9,5421,'0',17,TIMESTAMP '2025-10-03 12:25:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4010,10,5421,'0',21,TIMESTAMP '2025-10-03 12:45:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4011,11,5421,'0',16,TIMESTAMP '2025-10-03 13:05:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (4012,12,5421,'0',11,TIMESTAMP '2025-10-03 13:25:00');

INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5001,1,5435,'0',11,TIMESTAMP '2025-10-03 18:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5002,2,5435,'0',16,TIMESTAMP '2025-10-03 18:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5003,3,5435,'0',21,TIMESTAMP '2025-10-03 18:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5004,4,5435,'0',17,TIMESTAMP '2025-10-03 19:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5005,5,5435,'0',12,TIMESTAMP '2025-10-03 19:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5006,6,5435,'0',8,TIMESTAMP '2025-10-03 19:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5007,7,5435,'0',20,TIMESTAMP '2025-10-03 20:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5008,8,5435,'0',13,TIMESTAMP '2025-10-03 20:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5009,9,5435,'0',43,TIMESTAMP '2025-10-03 20:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5010,10,5435,'0',45,TIMESTAMP '2025-10-03 21:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5011,11,5435,'0',48,TIMESTAMP '2025-10-03 21:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (5012,12,5435,'0',50,TIMESTAMP '2025-10-03 21:40:00');
/
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6001,1,5437,'0',11,TIMESTAMP '2025-10-06 10:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6002,2,5437,'0',16,TIMESTAMP '2025-10-06 10:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6003,3,5437,'0',21,TIMESTAMP '2025-10-06 10:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6004,4,5437,'0',17,TIMESTAMP '2025-10-06 11:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6005,5,5437,'0',12,TIMESTAMP '2025-10-06 11:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6006,6,5437,'0',8,TIMESTAMP '2025-10-06 11:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6007,7,5437,'0',20,TIMESTAMP '2025-10-06 12:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6008,8,5437,'0',13,TIMESTAMP '2025-10-06 12:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6009,9,5437,'0',43,TIMESTAMP '2025-10-06 12:40:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6010,10,5437,'0',45,TIMESTAMP '2025-10-06 13:00:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6011,11,5437,'0',48,TIMESTAMP '2025-10-06 13:20:00');
INSERT INTO Path(pathID,pathOrder,trainID,isPlanned,facilityID,arrivalTime) VALUES (6012,12,5437,'0',50,TIMESTAMP '2025-10-06 13:40:00');
/

--Freight
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2001,50,12,DATE '2025-10-03',5);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2002,13,11,DATE '2025-10-03',3);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2003,50,11,DATE '2025-10-03',2);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2004,50,21,DATE '2025-10-03',2);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2005,20,11,DATE '2025-10-03',3);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2006,12,50,DATE '2025-10-03',5);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2007,50,5,DATE '2025-10-03', 3);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2050,12,50,DATE '2025-10-06',5);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2051,11,50,DATE '2025-10-06',2);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2052,11,50,DATE '2026-01-01',2);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2053,51,13,DATE '2026-01-01',3);
INSERT INTO Freight(freightID,origin,destination,creationDate, freightType) VALUES (2054,7,11,DATE '2026-01-01',3);
/
--RollingStock

    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('5621',1,'PT509017800',DATE '1995-01-01',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('5623',1,'PT509017800',DATE '1995-04-01',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('5630',1,'PT509017800',DATE '1996-01-02',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('1903',2,'PT509017800',DATE '1981-04-07',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('5034',3,'PT509017800',DATE '2017-02-15',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('5036',3,'PT509017800',DATE '2017-02-01',50);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('335.001',3,'PT507832388',DATE '2019-05-07',5);
    INSERT INTO RollingStock(plateNumber,modelID,trainOperatorVat,service,homeFacilityID) VALUES ('335.003',3,'PT507832388',DATE '2019-06-03',5);
    -- Regmms 32 94 356 3
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563077', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 20);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563078', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 20);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563079', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 20);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563080', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 20);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563081', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563082', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563083', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563084', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563085', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563086', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563087', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563088', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563089', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 13);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563090', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563091', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3563092', 1104, 'PT509017800', TO_DATE('02/05/1987', 'DD/MM/YYYY'), 50);
    /
    -- Tadgs 32 94 082 3
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0823045', 1245, 'PT509017800', TO_DATE('12/04/1990', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0823046', 1245, 'PT509017800', TO_DATE('12/04/1990', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0823047', 1245, 'PT509017800', TO_DATE('12/04/1990', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0823048', 1245, 'PT509017800', TO_DATE('12/04/1990', 'DD/MM/YYYY'), 50);

    -- Tdgs 41 94 074 1
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741001', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741002', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741003', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741004', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741005', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('0741006', 1278, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);

    -- Gabs 81 94 181 1
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('1811010', 1323, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('1811011', 1323, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('1811012', 1323, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('1811013', 1323, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('1811014', 1323, 'PT509017800', TO_DATE('03/02/1977', 'DD/MM/YYYY'), 50);
    /
    -- Kbs 41 94 333
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330001', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330002', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330003', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 12);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330004', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330005', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330006', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330007', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 12);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330008', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330009', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);
    INSERT INTO RollingStock(plateNumber, modelID, trainOperatorVat, service, homeFacilityID) VALUES ('3330010', 1212, 'PT509017800', TO_DATE('01/09/2005', 'DD/MM/YYYY'), 50);

/

--Locomotive

INSERT INTO Locomotive(plateNumber,name) VALUES ('5621','Inês');
INSERT INTO Locomotive(plateNumber,name) VALUES ('5623','Paz');
INSERT INTO Locomotive(plateNumber,name) VALUES ('5630','Helena');
INSERT INTO Locomotive(plateNumber,name) VALUES ('1903','Eva');
INSERT INTO Locomotive(plateNumber,name) VALUES ('5034','Adriana');
INSERT INTO Locomotive(plateNumber,name) VALUES ('5036','Marina');
INSERT INTO Locomotive(plateNumber,name) VALUES ('335.001',NULL);
INSERT INTO Locomotive(plateNumber,name) VALUES ('335.003',NULL);
/
--Wagon

INSERT INTO Wagon(plateNumber) VALUES ('3563077');
INSERT INTO Wagon(plateNumber) VALUES ('3563078');
INSERT INTO Wagon(plateNumber) VALUES ('3563079');
INSERT INTO Wagon(plateNumber) VALUES ('3563080');
INSERT INTO Wagon(plateNumber) VALUES ('3563081');
INSERT INTO Wagon(plateNumber) VALUES ('3563082');
INSERT INTO Wagon(plateNumber) VALUES ('3563083');
INSERT INTO Wagon(plateNumber) VALUES ('3563084');
INSERT INTO Wagon(plateNumber) VALUES ('3563085');
INSERT INTO Wagon(plateNumber) VALUES ('3563086');
INSERT INTO Wagon(plateNumber) VALUES ('3563087');
INSERT INTO Wagon(plateNumber) VALUES ('3563088');
INSERT INTO Wagon(plateNumber) VALUES ('3563089');
INSERT INTO Wagon(plateNumber) VALUES ('3563090');
INSERT INTO Wagon(plateNumber) VALUES ('3563091');
INSERT INTO Wagon(plateNumber) VALUES ('3563092');
/
INSERT INTO Wagon(plateNumber) VALUES ('0823045');
INSERT INTO Wagon(plateNumber) VALUES ('0823046');
INSERT INTO Wagon(plateNumber) VALUES ('0823047');
INSERT INTO Wagon(plateNumber) VALUES ('0823048');
INSERT INTO Wagon(plateNumber) VALUES ('0741001');
INSERT INTO Wagon(plateNumber) VALUES ('0741002');
INSERT INTO Wagon(plateNumber) VALUES ('0741003');
INSERT INTO Wagon(plateNumber) VALUES ('0741004');
INSERT INTO Wagon(plateNumber) VALUES ('0741005');
INSERT INTO Wagon(plateNumber) VALUES ('0741006');
INSERT INTO Wagon(plateNumber) VALUES ('1811010');
INSERT INTO Wagon(plateNumber) VALUES ('1811011');
INSERT INTO Wagon(plateNumber) VALUES ('1811012');
INSERT INTO Wagon(plateNumber) VALUES ('1811013');
INSERT INTO Wagon(plateNumber) VALUES ('1811014');
INSERT INTO Wagon(plateNumber) VALUES ('3330001');
INSERT INTO Wagon(plateNumber) VALUES ('3330002');
INSERT INTO Wagon(plateNumber) VALUES ('3330003');
INSERT INTO Wagon(plateNumber) VALUES ('3330004');
INSERT INTO Wagon(plateNumber) VALUES ('3330005');
INSERT INTO Wagon(plateNumber) VALUES ('3330006');
INSERT INTO Wagon(plateNumber) VALUES ('3330007');
INSERT INTO Wagon(plateNumber) VALUES ('3330008');
INSERT INTO Wagon(plateNumber) VALUES ('3330009');
INSERT INTO Wagon(plateNumber) VALUES ('3330010');
/
--WagonGoodType

INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563077',1,50);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563078',2,75);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563079',3,60);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563080',1,40);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563081',2,55);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563082',3,30);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563083',1,80);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563084',2,45);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563085',3,70);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563086',1,65);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563087',2,90);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563088',3,35);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563089',1,60);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563090',2,50);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563091',3,80);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3563092',1,70);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0823045',2,40);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0823046',3,60);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0823047',1,55);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0823048',2,65);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741001',3,75);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741002',1,80);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741003',2,35);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741004',3,50);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741005',1,45);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('0741006',2,60);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('1811010',3,70);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('1811011',1,55);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('1811012',2,65);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('1811013',3,40);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('1811014',1,90);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330001',2,75);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330002',3,80);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330003',1,60);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330004',2,50);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330005',3,45);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330006',1,70);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330007',2,85);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330008',3,55);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330009',1,65);
INSERT INTO WagonGoodType(plateNumber,goodTypeID,quantity) VALUES ('3330010',2,90);
/
--ModelGauge

INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1104,1);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (985,1);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (987,1);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (987,2);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1523,1);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1523,2);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1212,1);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1212,2);
INSERT INTO ModelGauge(modelID, gaugeID) VALUES (1245,1);
/


--Segment

INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (1,1,1,'1',8000,4,2618);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (3,1,2,'1',8000,4,2443);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (10,1,3,'1',8000,2,26560);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (11,2,3,'1',8000,2,10000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (15,1,4,'1',8000,2,5286);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (16,2,4,'1',8000,2,6000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (14,1,5,'1',8000,2,10387);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (12,2,5,'1',8000,2,12000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (13,3,5,'1',8000,2,3100);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (20,1,6,'1',6400,2,4890);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (18,1,7,'1',8000,1,6000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (21,2,7,'1',8000,1,5000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (22,3,7,'1',8000,1,12000);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (25,1,8,'1',8000,1,20829);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (26,1,9,'1',8000,1,4264);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (30,1,21,'1',8000,2,3883);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (31,1,22,'1',8400,2,1174);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (32,2,22,'1',8000,2,2534);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (33,1,23,'1',8000,2,1566);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (34,2,23,'1',8000,2,1453);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (35,1,24,'1',8100,2,3597);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (36,2,24,'1',8000,2,4334);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (50,1,30,'1',8000,2,3555);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (55,1,31,'1',8000,2,3470);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (54,2,31,'1',8000,2,3350);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (53,3,31,'1',8000,2,1720);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (52,4,31,'1',8000,2,1760);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (51,5,31,'1',8000,2,1222);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (58,1,32,'1',8000,2,8050);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (59,1,35,'1',8000,2,22320);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (60,1,36,'1',8000,2,16310);
INSERT INTO Segment(segmentID,segmentOrder,lineID,isElectric,maxWeight,numTracks,length) VALUES (61,1,37,'1',8000,2,15200);
/

--TrainLocomotive

INSERT INTO TrainLocomotive(trainID,plateNumber) VALUES (5421,'5621');
INSERT INTO TrainLocomotive(trainID,plateNumber) VALUES (5421,'5623');
INSERT INTO TrainLocomotive(trainID,plateNumber) VALUES (5435,'5623');
INSERT INTO TrainLocomotive(trainID,plateNumber) VALUES (5437,'5621');
/

--Siding

INSERT INTO Siding(sidingID,sidingPosition,sidingLength,segmentID) VALUES (1,2000,864,21);
INSERT INTO Siding(sidingID,sidingPosition,sidingLength,segmentID) VALUES (2,11000,266,25);

--PathDeparture
--Train 5421
INSERT INTO PathDeparture(pathID,departureTime) VALUES (1001,TIMESTAMP '2025-10-03 9:45:00');
--Train 5435
INSERT INTO PathDeparture(pathID,departureTime) VALUES (2001,TIMESTAMP '2025-10-03 18:01:00');
--Train 5437
INSERT INTO PathDeparture(pathID,departureTime) VALUES (3001,TIMESTAMP '2025-10-06 10:14:00');

INSERT INTO PathDeparture(pathID,departureTime) VALUES (4001,TIMESTAMP '2025-10-03 09:47:00');

/
--TrainFreight

INSERT INTO TrainFreight(freightID,trainID) VALUES (2001,5421);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2002,5421);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2003,5421);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2004,5421);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2005,5435);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2006,5435);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2007,5435);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2050,5437);
INSERT INTO TrainFreight(freightID,trainID) VALUES (2051,5437);
/


INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330001',2001);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330002',2001);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330004',2001);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330005',2001);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330006',2001);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563089',2002);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('1811011',2003);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('1811012',2003);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('1811013',2004);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563077',2005);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563078',2005);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563079',2005);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563080',2005);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330003',2006);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330007',2006);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563090',2007);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563091',2007);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3563092',2007);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330001',2050);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330002',2050);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330004',2050);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330005',2050);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('3330006',2050);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('1811011',2051);
INSERT INTO WagonFreight(plateNumber,freightID) VALUES ('1811012',2051);