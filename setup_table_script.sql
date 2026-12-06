DROP TABLE Driver CASCADE;
DROP TABLE Vehicle CASCADE;
DROP TABLE Billing CASCADE;
DROP TABLE Station CASCADE;
DROP TABLE ChargingSession CASCADE;
DROP TABLE Charger CASCADE;
DROP TABLE Reservation CASCADE;
DROP TABLE MaintenanceTicket CASCADE;
DROP TABLE Technician CASCADE;
DROP TABLE Plan CASCADE;

create table Plan(
PlanID INT GENERATED ALWAYS AS IDENTITY,
PlanName varchar2(100),
ReservationHourLimit INT NOT NULL,
ppKwLevel2 DOUBLE PRECISION NOT NULL,
ppKwDCFast DOUBLE PRECISION NOT NULL,
MonthlyFee DOUBLE PRECISION NOT NULL,
PRIMARY KEY (PlanID));


create table Driver (
DriverID INT GENERATED ALWAYS AS IDENTITY,
Name varchar2(100) NOT NULL,
Email varchar2(100) NOT NULL UNIQUE,
PhoneNumber varchar2(100) NOT NULL,
RegistrationDate DATE NOT NULL,
PlanID INT NOT NULL, PRIMARY KEY(DriverID),
FOREIGN KEY (PlanID) REFERENCES Plan(PlanID)
);

create table Vehicle (
VehicleID INT GENERATED ALWAYS AS IDENTITY,
Make varchar2(100) NOT NULL,
Model varchar2(100) NOT NULL,
Year INT NOT NULL,
LicensePlate varchar2(100) NOT NULL UNIQUE,
BatteryCapacity INT NOT NULL, ConnectorType varchar2(100) NOT NULL,
DriverID INT NOT NULL, PRIMARY KEY(VehicleID),
FOREIGN KEY (DriverID) REFERENCES Driver);


create table Station (
 StationID INT GENERATED ALWAYS AS IDENTITY,
 Name varchar2(100) NOT NULL,
 StreetAddress varchar2(100) NOT NULL,
 City varchar2(100) NOT NULL,
 PRIMARY KEY (StationID));

create table Technician( 
TechnicianID INT GENERATED ALWAYS AS IDENTITY, 
Name varchar2(100) NOT NULL, 
City varchar2(100) NOT NULL, 
PhoneNumber varchar2(100) NOT NULL, 
PRIMARY KEY (TechnicianID));

create table Charger(
ChargerID INT GENERATED ALWAYS AS IDENTITY, 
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
TicketID INT GENERATED ALWAYS AS IDENTITY, 
TechnicianID INT NOT NULL, 
OpenTime DATE NOT NULL, 
ChargerID INT NOT NULL, 
ResolutionTime DATE, 
RepairNotes varchar(255), 
IssueCategory varchar2(100) NOT NULL, 
PRIMARY KEY(TicketID), 
FOREIGN KEY(TechnicianID) REFERENCES Technician(TechnicianID), 
FOREIGN KEY(ChargerID) REFERENCES Charger(ChargerID),
CONSTRAINT maint_end_time_after CHECK(ResolutionTime IS NULL OR ResolutionTime > OpenTime)
); 

CREATE TABLE Reservation (
ReservationID  INT GENERATED ALWAYS AS IDENTITY,
ChargerID  INT NOT NULL,
VehicleID  INT NOT NULL,
StartTime DATE NOT NULL,
EndTime  DATE NOT NULL,
PRIMARY KEY(ReservationID),
FOREIGN KEY(ChargerID) REFERENCES Charger(ChargerID),
FOREIGN KEY(VehicleID) REFERENCES Vehicle(VehicleID),
CONSTRAINT res_charger_starttime_unique UNIQUE(ChargerID, StartTime),
CONSTRAINT res_endtime_after_starttime CHECK (EndTime IS NULL OR EndTime > StartTime),
CONSTRAINT res_same_day CHECK (TRUNC(StartTime) = TRUNC(EndTime))
);

create table ChargingSession(
ChargingSessionID INT GENERATED ALWAYS AS IDENTITY, 
ChargerID INT NOT NULL, 
VehicleID INT NOT NULL,
ReservationID INT UNIQUE, 
StartTime DATE NOT NULL, 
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
BillingID INT GENERATED ALWAYS AS IDENTITY,
Amount DOUBLE PRECISION NOT NULL,
IssueDate DATE NOT NULL,
PaymentDate DATE,
ChargingSessionID INT NOT NULL,
PRIMARY KEY(BillingID),
FOREIGN KEY (ChargingSessionID) REFERENCES ChargingSession(ChargingSessionID), 
CONSTRAINT billing_chargingsessionid_unique UNIQUE(ChargingSessionID)
);



