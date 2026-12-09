DROP TABLE Driver CASCADE CONSTRAINTS;
DROP TABLE Vehicle CASCADE CONSTRAINTS;
DROP TABLE Billing CASCADE CONSTRAINTS;
DROP TABLE Station CASCADE CONSTRAINTS;
DROP TABLE ChargingSession CASCADE CONSTRAINTS;
DROP TABLE Charger CASCADE CONSTRAINTS;
DROP TABLE Reservation CASCADE CONSTRAINTS;
DROP TABLE MaintenanceTicket CASCADE CONSTRAINTS;
DROP TABLE Technician CASCADE CONSTRAINTS;
DROP TABLE Plan CASCADE CONSTRAINTS;

DROP SEQUENCE plan_seq;
DROP SEQUENCE driver_seq;
DROP SEQUENCE vehicle_seq;
DROP SEQUENCE station_seq;
DROP SEQUENCE technician_seq;
DROP SEQUENCE charger_seq;
DROP SEQUENCE ticket_seq;
DROP SEQUENCE reservation_seq;
DROP SEQUENCE session_seq;
DROP SEQUENCE billing_seq;

CREATE SEQUENCE plan_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE driver_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE vehicle_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE station_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE technician_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE charger_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE ticket_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE reservation_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE session_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE billing_seq START WITH 1 INCREMENT BY 1;

create table Plan(
PlanID INT,
PlanName varchar2(100) NOT NULL,
ReservationHourLimit INT NOT NULL,
ppKwLevel2 DOUBLE PRECISION NOT NULL,
ppKwDCFast DOUBLE PRECISION NOT NULL,
MonthlyFee DOUBLE PRECISION NOT NULL,
PRIMARY KEY (PlanID));


create table Driver (
DriverID INT,
Name varchar2(100) NOT NULL,
Email varchar2(100) NOT NULL UNIQUE,
PhoneNumber varchar2(100) NOT NULL,
RegistrationDate DATE DEFAULT SYSDATE NOT NULL,
PlanID INT NOT NULL, PRIMARY KEY(DriverID),
FOREIGN KEY (PlanID) REFERENCES Plan(PlanID)
);

create table Vehicle (
VehicleID INT,
Make varchar2(100) NOT NULL,
Model varchar2(100) NOT NULL,
Year INT NOT NULL,
LicensePlate varchar2(100) NOT NULL UNIQUE,
BatteryCapacity INT NOT NULL, ConnectorType varchar2(100) NOT NULL,
DriverID INT NOT NULL, PRIMARY KEY(VehicleID),
FOREIGN KEY (DriverID) REFERENCES Driver);


create table Station (
 StationID INT,
 Name varchar2(100) NOT NULL,
 StreetAddress varchar2(100) NOT NULL,
 City varchar2(100) NOT NULL,
 PRIMARY KEY (StationID));

create table Technician( 
TechnicianID INT, 
Name varchar2(100) NOT NULL, 
City varchar2(100) NOT NULL, 
PhoneNumber varchar2(100) NOT NULL, 
PRIMARY KEY (TechnicianID));

create table Charger(
ChargerID INT, 
ConnectorType varchar2(100)  NOT NULL,
ModelName varchar2(100) NOT NULL,
ChargingLevel varchar2(100) NOT NULL, 
MaxPowerOutput DOUBLE PRECISION NOT NULL, 
InstallationDate DATE NOT NULL, 
StationID INT NOT NULL, 
PRIMARY KEY(ChargerID), 
FOREIGN KEY(StationID) REFERENCES Station(StationID)
);

create table MaintenanceTicket(
TicketID INT, 
TechnicianID INT NOT NULL, 
OpenTime DATE DEFAULT SYSDATE NOT NULL, 
ChargerID INT NOT NULL, 
ResolutionTime DATE, 
RepairNotes varchar2(255), 
IssueCategory varchar2(100) NOT NULL, 
PRIMARY KEY(TicketID), 
FOREIGN KEY(TechnicianID) REFERENCES Technician(TechnicianID), 
FOREIGN KEY(ChargerID) REFERENCES Charger(ChargerID),
CONSTRAINT maint_end_time_after CHECK(ResolutionTime IS NULL OR ResolutionTime > OpenTime)
); 

CREATE TABLE Reservation (
ReservationID  INT,
ChargerID  INT NOT NULL,
VehicleID  INT NOT NULL,
StartTime DATE NOT NULL,
EndTime  DATE,
PRIMARY KEY(ReservationID),
FOREIGN KEY(ChargerID) REFERENCES Charger(ChargerID),
FOREIGN KEY(VehicleID) REFERENCES Vehicle(VehicleID),
CONSTRAINT res_charger_starttime_unique UNIQUE(ChargerID, StartTime),
CONSTRAINT res_endtime_after_starttime CHECK (EndTime IS NULL OR EndTime > StartTime),
CONSTRAINT res_same_day CHECK (TRUNC(StartTime) = TRUNC(EndTime))
);

create table ChargingSession(
ChargingSessionID INT, 
ChargerID INT NOT NULL, 
VehicleID INT NOT NULL UNIQUE,
ReservationID INT UNIQUE, 
StartTime DATE DEFAULT SYSDATE NOT NULL, 
EndTime DATE, 
EnergyDelivered DOUBLE PRECISION, 
RecordedRate DOUBLE PRECISION NOT NULL, 
PRIMARY KEY(ChargingSessionID), 
FOREIGN KEY (ChargerID) REFERENCES Charger(ChargerID), 
FOREIGN KEY(VehicleID) REFERENCES Vehicle(VehicleID),
FOREIGN KEY(ReservationID) REFERENCES Reservation(ReservationID),
CONSTRAINT res_end_time_after CHECK(EndTime IS NULL OR EndTime > StartTime),
CONSTRAINT vehicle_start_time_unique UNIQUE(VehicleID, StartTime),
CONSTRAINT charger_start_time_unique UNIQUE(ChargerID, StartTime)
);


create table Billing (
BillingID INT,
Amount DOUBLE PRECISION NOT NULL,
IssueDate DATE DEFAULT SYSDATE NOT NULL,
PaymentDate DATE,
ChargingSessionID INT NOT NULL,
PRIMARY KEY(BillingID),
FOREIGN KEY (ChargingSessionID) REFERENCES ChargingSession(ChargingSessionID), 
CONSTRAINT billing_session_unique UNIQUE(ChargingSessionID)
);



INSERT INTO Plan VALUES (plan_seq.NEXTVAL, 'Pay-As-You-Go', 0, 0.50, 0.65, 0.00);
INSERT INTO Plan VALUES (plan_seq.NEXTVAL, 'Monthly Member', 30, 0.40, 0.50, 9.99);
INSERT INTO Plan VALUES (plan_seq.NEXTVAL, 'Fleet', 60, 0.30, 0.40, 29.99);

INSERT INTO Station VALUES (station_seq.NEXTVAL, 'Coopers Station', '839 N Arroyo Lane', 'Houston');
INSERT INTO Station VALUES (station_seq.NEXTVAL, 'Southwest Station', '923 S Hudson Dr', 'Austin');
INSERT INTO Station VALUES (station_seq.NEXTVAL, 'East Valley Station', '783 E Revington St', 'Dallas');

INSERT INTO Technician VALUES (technician_seq.NEXTVAL, 'Richard Collins', 'Houston', '748-293-9283');
INSERT INTO Technician VALUES (technician_seq.NEXTVAL, 'Christopher Reed', 'Austin', '938-283-9482');
INSERT INTO Technician VALUES (technician_seq.NEXTVAL, 'Martin Grey', 'Dallas', '372-948-2738');


INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772','HYC400', 'DC Fast', 150, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772','HYC200', 'Level 2', 11.5, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS','HYC300', 'DC Fast', 50, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS','HYC100', 'Level 2', 7.2, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS','HYC400', 'DC Fast', 150, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS', 'HYC200', 'Level 2', 11.5, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO','HYC300', 'DC Fast', 50, DATE '2024-08-05', 1);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO','HYC100', 'Level 2', 7.2, DATE '2024-08-05', 1);

INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772', 'HYC400', 'DC Fast', 150, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772', 'HYC200', 'Level 2', 11.5, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS', 'HYC300', 'DC Fast', 50, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS', 'HYC100', 'Level 2', 7.2, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS', 'HYC400', 'DC Fast', 150, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS', 'HYC200', 'Level 2', 11.5, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO', 'HYC300', 'DC Fast', 50, DATE '2024-08-05', 2);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO', 'HYC100', 'Level 2', 7.2, DATE '2024-08-05', 2);

INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772', 'HYC400', 'DC Fast', 150, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'J1772', 'HYC200', 'Level 2', 11.5, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS', 'HYC300', 'DC Fast', 50, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CCS', 'HYC100', 'Level 2', 7.2, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS', 'HYC400', 'DC Fast', 150, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'NACS',  'HYC200', 'Level 2', 11.5, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO', 'HYC300', 'DC Fast', 50, DATE '2024-08-05', 3);
INSERT INTO Charger VALUES (charger_seq.NEXTVAL, 'CHAdeMO', 'HYC100', 'Level 2', 7.2, DATE '2024-08-05', 3);



GRANT SELECT, INSERT, UPDATE, DELETE ON Plan TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Driver TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Vehicle TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Station TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Technician TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Charger TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON MaintenanceTicket TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Reservation TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON ChargingSession TO PUBLIC;
GRANT SELECT, INSERT, UPDATE, DELETE ON Billing TO PUBLIC;

GRANT SELECT ON plan_seq TO PUBLIC;
GRANT SELECT ON driver_seq TO PUBLIC;
GRANT SELECT ON vehicle_seq TO PUBLIC;
GRANT SELECT ON station_seq TO PUBLIC;
GRANT SELECT ON technician_seq TO PUBLIC;
GRANT SELECT ON charger_seq TO PUBLIC;
GRANT SELECT ON ticket_seq TO PUBLIC;
GRANT SELECT ON reservation_seq TO PUBLIC;
GRANT SELECT ON session_seq TO PUBLIC;
GRANT SELECT ON billing_seq TO PUBLIC;


