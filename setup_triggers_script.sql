create or replace trigger reservation_start_future after insert on Reservation for each row when (new.startTime < SYSDATE)
	begin
	raise_application_error(-20000, 'Reservation StartTime must occur after present time');
End reservation_start_future;
/


create or replace trigger reservation_hour_limit
After insert or update on Reservation
DECLARE
	overlimit INT;
BEGIN
	SELECT COUNT(*) INTO overlimit 
FROM (
	SELECT d.DriverID, TRUNC(r.StartTime, 'IW') AS WeekStart
	FROM Reservation r
	JOIN Vehicle v ON r.VehicleID = v.VehicleID
	JOIN Driver d ON v.DriverID = d.DriverID
	JOIN Plan p ON d.PlanID = p.PlanID
	WHERE TRUNC(r.StartTime) - TRUNC(r.StartTime, 'IW') < 6
	GROUP BY d.DriverID, TRUNC(r.startTime, 'IW'), p.ReservationHourLimit
	HAVING SUM((r.EndTime - r.StartTime) * 24) > p.ReservationHourLimit
);
IF overlimit > 0 THEN
	RAISE_APPLICATION_ERROR(-20000, 'Driver has reached max reservation hours allowed');
END IF;
END;
/


create or replace trigger prevent_session_overlap AFTER INSERT OR UPDATE ON ChargingSession
DECLARE
	overlap_count INT;
BEGIN
	SELECT COUNT(*) INTO overlap_count
	FROM ChargingSession s1, ChargingSession s2
	WHERE s1.ChargingSessionID <> s2.ChargingSessionID
	AND (s1.vehicleID = s2.vehicleID OR s1.chargerID = s2.chargerID)
AND (s1.EndTime is NULL OR s2.StartTime < s1.EndTime)
AND (s2.EndTime IS NULL OR s1.StartTime < s2.EndTime);

IF overlap_count > 0 THEN
	RAISE_APPLICATION_ERROR(-20000, 'Charging sessions cannot overlap');
END IF;

END;
/



create or replace trigger charger_under_maintenance
before insert or update of ChargerID ON ChargingSession
FOR EACH ROW
DECLARE
	underMaintenance INT;
BEGIN
	SELECT COUNT(*) INTO underMaintenance
FROM MaintenanceTicket
WHERE ChargerID = :NEW.ChargerID AND ResolutionTime IS NULL;

If underMaintenance > 0 THEN
		RAISE_APPLICATION_ERROR(-20000, 'Charger is currently under maintenance');
	END IF;
END;
/
	


create or replace trigger connector_compatibility 
After insert or update on ChargingSession 
DECLARE
	type_mismatches INT;
BEGIN
SELECT COUNT(*) INTO type_mismatches
FROM ChargingSession join Vehicle on ChargingSession.VehicleID = Vehicle.VehicleID join Charger on ChargingSession.ChargerID = Charger.ChargerID Where Vehicle.ConnectorType <> Charger.ConnectorType;

IF type_mismatches > 0 THEN
	RAISE_APPLICATION_ERROR(-20000, 'Connector types between charger and vehicle must match');

END IF;
END;
/



create or replace trigger session_res_overlap
before insert on ChargingSession
FOR EACH ROW
DECLARE
	overlap_count INT;
BEGIN
	SELECT COUNT(*) INTO overlap_count
	FROM Reservation r
	WHERE r.ChargerID = :NEW.ChargerID
	AND r.VehicleID != :NEW.VehicleID
	AND r.StartTime <= SYSDATE
	AND r.EndTime > SYSDATE;

	If overlap_count > 0 THEN
		RAISE_APPLICATION_ERROR(-20000, 'Charger is already reserved for another vehicle');
	
	END IF;

END;
/


create or replace trigger prevent_reservation_overlap after insert or update on Reservation
DECLARE
	overlap_count INT;
BEGIN
	SELECT COUNT(*) INTO overlap_count FROM Reservation r1, Reservation r2 WHERE r1.ReservationID <> r2.ReservationID AND r1.chargerID = r2.chargerID AND r1.StartTime < r2.endTime AND r2.StartTime < r1.EndTime;

IF overlap_count > 0 THEN RAISE_APPLICATION_ERROR(-20000, 'Reservations cannot overlap for the same charger');
END IF;
END;
/




CREATE OR REPLACE TRIGGER res_connector_compatibility
AFTER INSERT OR UPDATE ON Reservation
DECLARE
	connector_mismatch INT;
BEGIN
	SELECT COUNT(*) INTO connector_mismatch
	FROM Reservation join Vehicle ON Reservation.VehicleID = Vehicle.VehicleID join Charger ON Reservation.ChargerID = Charger.ChargerID Where Vehicle.ConnectorType <> Charger.ConnectorType;

If connector_mismatch > 0 THEN 
	RAISE_APPLICATION_ERROR(-20000, 'Connector types between charger and vehicle must match');
END IF;
END;
/



CREATE OR REPLACE TRIGGER reservation_under_maintenance
BEFORE INSERT ON Reservation
FOR EACH ROW
DECLARE
	underMaintenance INT;
BEGIN
	SELECT COUNT(*) INTO underMaintenance FROM MaintenanceTicket
	WHERE ChargerID = :NEW.ChargerID AND ResolutionTime IS NULL;
	
IF underMaintenance > 0 THEN RAISE_APPLICATION_ERROR(-20000, 'Charger is under maintenance');
END IF;
END;
/



CREATE OR REPLACE trigger prevent_maint_during_session
BEFORE INSERT ON MaintenanceTicket
FOR EACH ROW
DECLARE
	activeSessions INT;
BEGIN
	SELECT COUNT(*) INTO activeSessions
	FROM ChargingSession
	WHERE ChargerID = :NEW.chargerID
	AND EndTime IS NULL;

	IF activeSessions > 0 THEN
		RAISE_APPLICATION_ERROR(-20000, 'Cannot create maintenance ticket while charger is in use');
END IF;
END;
/



CREATE OR REPLACE trigger prevent_res_deletion
BEFORE DELETE ON Reservation
FOR EACH ROW
BEGIN
		IF :OLD.StartTime <= SYSDATE THEN
			RAISE_APPLICATION_ERROR(-20000, 'Cannot delete a past or currrent reservation');
		END IF;
END;
/


