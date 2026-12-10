
/*
 | Name:   Joe Grimes, Justin Falcon
 | Course: CSC460
 | Assignment: Prog4
 | Instructor: L. McCann
 | Due Date: 12/10/26 2:00 PM
 | 			 	
 | Description: This assignment is meant to replicate a Public Electric Vehicle Charging Network. A database will be pre-constructed for this program to interact with,
 |			 which will allow this program to fulfill a variety of functionalities. Registering customers and their vehicles, creating/deleting reservations and charging sessions,
 |			 tracking and processing session payments, updating customer plan rates, handling maintenance tickets on broken equipment etc.
 |			 All functionalities are dependent upon connection to the database, and the existence of its expected tables. (Refer to the readme.md for further configuration)
 | Language: Java 25
 | Deficiencies: Know of no unsatisfied requirements and no logic errors
 */

import java.sql.*;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.Set;

public class Prog4 {

	public enum UserOption {
		REGISTER_DRIVER(1, "Register a driver"), REGISTER_VEHICLE(2, "Register a vehicle"),
		CREATE_RESERVATION(3, "Create a reservation"), DELETE_RESERVATION(4, "Delete a reservation"),
		START_CHARGING_SESSION(5, "Start a charging session"), END_CHARGING_SESSION(6, "End a charging session"),
		RECORD_PAYMENT(7, "Record a payment"), UPDATE_CHARGING_RATE(8, "Update charging rates"),
		OPEN_TICKET(9, "Open a maintenance ticket"), CLOSE_TICKET(10, "Resolve a maintenance ticket"),
		QUERY1(11, "Query 1: Charger utilization"), QUERY2(12, "Query 2: Drivers with unpaid charges"),
		QUERY3(13, "Query 3: Tickets by charger model"), QUERY4(14, "Query 4: Custom query"),
		QUIT_MENU(15, "Exit the application");

		private final int optionNumber;
		private final String optionDescripton;

		UserOption(int optionNumber, String optionDescription) {
			this.optionNumber = optionNumber;
			this.optionDescripton = optionDescription;
		}

		public int getOptionNumber() {
			return optionNumber;
		}

		public static UserOption getOptionFromNumber(int optionNumber) {
			for (UserOption userOption : values()) {
				if (userOption.optionNumber == optionNumber) {
					return userOption;
				}
			}

			return null;
		}

		public String getOptionDescription() {
			return optionDescripton;
		}

	}

	public static void main(String[] args) {
		Scanner userInputScanner = new Scanner(System.in);

		// switch oracleURL after done testing to run on lectura
		// final String oracleURL = "jdbc:oracle:thin:@aloe.cs.arizona.edu:1521:oracle";
		final String oracleURL = "jdbc:oracle:thin:@127.0.0.1:1522:oracle";
		String username = "jgrimes7";
		String password = "a9586";
		if (args.length == 2) {
			username = args[0];
			password = args[1];
		}


		try {

			Class.forName("oracle.jdbc.OracleDriver");

		} catch (ClassNotFoundException e) {

			System.err.println("""
					*** ClassNotFoundException:  Error loading Oracle JDBC driver.
					\tPerhaps the driver is not on the Classpath?""");
			System.exit(-1);

		}

		Connection dbconn = getConnection(oracleURL, username, password);

		boolean isRunning = true;

		while (isRunning) {
			UserOption chosenOption = menu(userInputScanner);

			if (chosenOption == null) {
				System.out.println("Please enter a valid option.");
				continue;
			}

			switch (chosenOption) {
			case REGISTER_DRIVER -> handleRegisterDriver(dbconn, userInputScanner);
			case REGISTER_VEHICLE -> handleRegisterVehicle(dbconn, userInputScanner);
			case CREATE_RESERVATION -> handleCreateReservation(dbconn, userInputScanner);
			case DELETE_RESERVATION -> handleDeleteReservation(dbconn, userInputScanner);
			case START_CHARGING_SESSION -> handleStartChargingSession(dbconn, userInputScanner);
			case END_CHARGING_SESSION -> handleEndChargingSession(dbconn, userInputScanner);
			case RECORD_PAYMENT -> handleRecordPayment(dbconn, userInputScanner);
			case UPDATE_CHARGING_RATE -> handleUpdateChargingRates(dbconn, userInputScanner);
			case OPEN_TICKET -> handleOpenTicket(dbconn, userInputScanner);
			case CLOSE_TICKET -> handleCloseTicket(dbconn, userInputScanner);
			case QUERY1 -> handleQuery1(dbconn, userInputScanner);
			case QUERY2 -> handleQuery2(dbconn, userInputScanner);
			case QUERY3 -> handleQuery3(dbconn, userInputScanner);
			case QUERY4 -> handleQuery4(dbconn, userInputScanner);
			case QUIT_MENU -> isRunning = false;
			default -> System.out.println("Please enter a valid option.");
			}
		}

		System.out.println("Goodbye!");
		System.exit(0);

	}

	/*---------------------------------------------------------------------
	|  Method getConnection
	|
	|  Purpose: This method serves to establish a connection to a database via username/password
	|						
	|  Pre-condition: None
	|
	|  Post-condition: If the credenitials are valid, a connection to the database will be returned
	|
	|  Parameters: url, the URL of the database
				   username, the given username String
				   password, the given password String
	|     
	|  Returns: A connection to the database if url and credentials are valid. Otherwise nothing and the program terminates.
	*-------------------------------------------------------------------*/
	private static Connection getConnection(String url, String username, String password) {

		Connection dbconn = null;

		try {
			dbconn = DriverManager.getConnection(url, username, password);

		} catch (SQLException e) {

			System.err.println("*** SQLException:  " + "Could not open JDBC connection.");
			System.err.println("\tMessage:   " + e.getMessage());
			System.err.println("\tSQLState:  " + e.getSQLState());
			System.err.println("\tErrorCode: " + e.getErrorCode());
			System.exit(-1);

		}

		return dbconn;
	}

	/*---------------------------------------------------------------------
	|  Method userOption
	|
	|  Purpose: This method serves to display the menu and receive input from the user for the 
	|			selected functionality.
	|						
	|  Pre-condition: Scanner should be valid and wired to system.in
	|
	|  Post-condition: The menu will be printed to the user, and input will be received from the user
	|				   for their desired selection.
	|
	|  Parameters: userInputScanner, the scanner to receive input from user
	|     
	|  Returns: The selected option from the user
	*-------------------------------------------------------------------*/
	private static UserOption menu(Scanner userInputScanner) {

		for (UserOption userOption : UserOption.values()) {
			System.out
					.println(Integer.toString(userOption.getOptionNumber()) + ". " + userOption.getOptionDescription());
		}

		System.out.println("Please enter in the option you wish to select: ");

		int selectedOptionNumber = getUserInt(userInputScanner);

		UserOption selectedOption = UserOption.getOptionFromNumber(selectedOptionNumber);

		return selectedOption;
	}

	/*---------------------------------------------------------------------
	|  Method getUserINt
	|
	|  Purpose: This method serves to receive an integer from the user, and will fence inputs to be strictly ints
	|						
	|  Pre-condition: Scanner should be valid and wired to system.in
	|
	|  Post-condition: An int will be received from the user
	|
	|  Parameters: userInputScanner, the scanner to receive input from user
	|     
	|  Returns: the int the user has entered
	*-------------------------------------------------------------------*/
	private static int getUserInt(Scanner userInputScanner) {
		while (true) {
			try {
				int value = userInputScanner.nextInt();
				userInputScanner.nextLine();
				return value;
			} catch (InputMismatchException e) {
				userInputScanner.nextLine();
				System.out.println("Enter a valid integer");
			}
		}
	}

	/*---------------------------------------------------------------------
	|  Method getUserDouble
	|
	|  Purpose: This method serves to receive a double from the user, and will fence inputs to be a strictly non negative double
	|						
	|  Pre-condition: Scanner should be valid and wired to system.in
	|
	|  Post-condition: A double will be received from the user
	|
	|  Parameters: userInputScanner, the scanner to receive input from user
	|     
	|  Returns: the double the user has entered
	*-------------------------------------------------------------------*/
	private static double getUserDouble(Scanner userInputScanner) {
		while (true) {
			try {
				double value = userInputScanner.nextDouble();
				if (value < 0) {
					System.out.println("Enter non negative value");
					continue;
				}
				userInputScanner.nextLine();
				return value;
			} catch (InputMismatchException e) {
				userInputScanner.nextLine();
				System.out.println("Enter a valid double");
			}
		}
	}

	/*---------------------------------------------------------------------
	|  Method getString
	|
	|  Purpose:  This method serves to receive a String from the user
	|						
	|  Pre-condition: Scanner should be valid and wired to system.in
	|
	|  Post-condition: A String will be received from the user
	|
	|  Parameters: userInputScanner, the scanner to receive input from user
	|     
	|  Returns: the String the user has entered
	*-------------------------------------------------------------------*/
	private static String getUserString(Scanner userInputScanner) {
		return userInputScanner.nextLine();
	}

	/*---------------------------------------------------------------------
	|  Method handleRegisterDriver
	|
	|  Purpose: This method serves to register a new driver within the database. 
	|			The user will be prompted to enter their name, email, phonenumber,
	|			and select a pricing plan.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A new driver entity will be entered to the database from user input
	|
	|  Parameters: dbconn, the active connection to the database
				   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleRegisterDriver(Connection dbconn, Scanner userInputScanner) {
		// prompt user for name, email, phone number
		System.out.println("Enter name:");
		String name = getUserString(userInputScanner);
		System.out.println("Enter Email:");
		String email = getUserString(userInputScanner);
		System.out.println("Enter phone number(XXX-XXX-XXXX)");
		String phoneNumber = getUserString(userInputScanner);
		System.out.println("Please select a pricing plan:");
		int planID = 0;
		while (true) {
			System.out.println("1. Pay-As-You-Go");
			System.out.println("2. Monthly Member");
			System.out.println("3. Fleet");
			planID = getUserInt(userInputScanner);
			if (planID == 1 || planID == 2 || planID == 3) {
				break;
			}
			System.out.println("Please enter valid plan option.");
		}

		String query = "INSERT INTO jgrimes7.DRIVER (DriverID, Name, Email, PhoneNumber, PlanID) VALUES (jgrimes7.driver_seq.NEXTVAL, '"
				+ name + "', '" + email + "', '" + phoneNumber + "', " + planID + ")";
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			stmt.close();
			System.out.println("Driver successfully registered");
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	/*---------------------------------------------------------------------
	|  Method handleRegisterVehicle
	|
	|  Purpose: This method serves to register a new vehicle within the database.
	|			The user will be prompted for the make, model, year, license plate,
	|			and charger type. After receiving all vehicle inputs the user will be prompted
	|			to enter an email they want to associate the new vehicle with. Invalid
	|			provided emails not associated with an existing driver cause an early return.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A new vehicle entity with provided user inputs will be registered within
	|				   the database. It will be tied to the driver entity from their email
	|				   assuming a driver exists.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleRegisterVehicle(Connection dbconn, Scanner userInputScanner) {
		// make model year license plate battery capacity conector type driver name
		System.out.println("Enter make:");
		String make = getUserString(userInputScanner);
		System.out.println("Enter Model:");
		String model = getUserString(userInputScanner);
		System.out.println("Enter Year");
		int year = getUserInt(userInputScanner);
		System.out.println("Enter license plate");
		String licensePlate = getUserString(userInputScanner);
		System.out.println("Enter battery capacity");
		int batteryCapacity = getUserInt(userInputScanner);
		String connectorType;
		while (true) {
			System.out.println("Enter Connector Type: J1772, CCS, NACS, CHAdeMO");
			connectorType = getUserString(userInputScanner);
			String input = connectorType.toUpperCase();
			if (input.equals("J1772") || input.equals("CCS") || input.equals("NACS") || input.equals("CHADEMO")) {
				connectorType = input;
				break;
			}
			System.out.println("Please enter a valid connector type");
		}
		System.out.println("Please enter the driver email you want to tie the vehicle to");
		String email = getUserString(userInputScanner);
		ResultSet rs = null;
		try {
			int driverID = findDriverByEmail(dbconn, email);
			if (driverID == 0) {
				System.out.println("Driver not found with associated email");
				return;
			}
			String query = "INSERT INTO jgrimes7.VEHICLE (VehicleID, Make, Model, Year, LicensePlate, BatteryCapacity, ConnectorType, DriverID) VALUES (jgrimes7.vehicle_seq.NEXTVAL, '"
					+ make + "', '" + model + "', " + year + ", '" + licensePlate + "', " + batteryCapacity + ", '"
					+ connectorType + "', " + driverID + ")";
			Statement insertStmt = dbconn.createStatement();
			insertStmt.execute(query);
			insertStmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	/*---------------------------------------------------------------------
	|  Method handleCreateReservation
	|
	|  Purpose: This method serves to create a new reservation for a driver.
	|			They will be prompted to enter their email, license plate of vehicle they
	|			want to schedule a reservation for, and a city they wish to make a reservation within.
	|			All compatible connector types to that vehicle at stations within that city will be listed to the user,
	|			and they will be prompted to select one of those chargers to schedule an appointment with. 
	|			After selecting the charger, the user will provide the date and time they wish to schedule an appointment.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A new reservation will be created within the database for a particular vehicle, and charger
	|				   at the user provided date(assuming there are no scheduling conflicts).
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleCreateReservation(Connection dbconn, Scanner userInputScanner) {
		System.out.println("----New Reservation----");
		System.out.println("Enter email");
		String email = getUserString(userInputScanner);
		int driverID = findDriverByEmail(dbconn, email);
		if (driverID == 0) {
			System.out.println("No driver found with that email");
			return;
		}
		System.out.println("Enter license plate");
		String licensePlate = getUserString(userInputScanner);
		int vehicleID = findVehicleFromPlateAndDriver(dbconn, licensePlate, driverID);
		if (vehicleID == 0) {
			System.out.println("No vehicle found under that license plate");
			return;
		}

		String connectorType = findConnectorTypeFromVehicleID(dbconn, vehicleID);

		System.out.println("Enter city to to make reservation");
		String city = getUserString(userInputScanner);

		String query = "SELECT Charger.chargerID, Name, StreetAddress, City, ChargingLevel, MaxPowerOutput, ModelName from jgrimes7.station join jgrimes7.charger on jgrimes7.station.stationid = jgrimes7.charger.stationid "
				+ "where UPPER(station.city) = UPPER('" + city + "') AND jgrimes7.charger.ConnectorType = UPPER('"
				+ connectorType + "')";
		Set<Integer> foundChargerIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			String headerFormat = "%-4s %-20s %-20s %-10s %-8s %6s %-8s%n";
			String format = "%-4d %-20s %-20s %-10s %-8s %6.1f %-8s%n";

			while (rs.next()) {
				if (!found) {
					System.out.printf(headerFormat, "ID", "Station", "Address", "City", "Level", "kW", "Model");
				}
				found = true;
				foundChargerIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
						rs.getString(5), rs.getDouble(6), rs.getString(7));
			}
			stmt.close();
			if (!found) {
				System.out.println("No chargers found in given city");
				return;
			}
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		System.out.println("Enter charger ID you wish to create a reservation for");
		int chargerID = 0;
		while (true) {
			chargerID = getUserInt(userInputScanner);
			if (foundChargerIDs.contains(chargerID)) {
				break;
			}
			System.out.println("ChargerID not valid within target city. Please enter valid chargerID");
		}

		System.out.println("Enter date (yyyy-MM-dd)");
		String date = getUserString(userInputScanner);
		System.out.println("Enter start time (HH:mm)");
		String start = getUserString(userInputScanner);
		System.out.println("Enter end time (HH:mm)");
		String end = getUserString(userInputScanner);
		query = "INSERT INTO jgrimes7.Reservation (ReservationID, ChargerID, VehicleID, StartTime, EndTime) VALUES (jgrimes7.reservation_seq.NEXTVAL, "
				+ chargerID + ", " + vehicleID + ", TO_DATE('" + date + " " + start + "', 'YYYY-MM-DD HH24:MI'), "
				+ "TO_DATE('" + date + " " + end + "', 'YYYY-MM-DD HH24:MI'))";
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			System.out.println("Reservation successfully reserved");
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	/*---------------------------------------------------------------------
	|  Method handleDeleteReservation
	|
	|  Purpose: This method serves to handle deletion of a reservation for a driver.
	|			They will be prompted for email, and all reservations associated with that email
	|			Will be shown. The user will then select a reservation from that 
	|			list(if any are present) to delete
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A specified reservation from the user will be deleted.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleDeleteReservation(Connection dbconn, Scanner userInputScanner) {
		System.out.println("Enter email");
		String email = getUserString(userInputScanner);
		int driverID = findDriverByEmail(dbconn, email);
		if (driverID == 0) {
			System.out.println("No driver found within that email");
			return;
		}
		String query = "SELECT Reservation.ReservationID, Driver.Name, Vehicle.Make, Vehicle.Model, Vehicle.Year, Charger.ModelName, "
				+ "TO_CHAR(Reservation.StartTime, 'YYYY-MM-DD HH24:MI'), Station.Name, Station.StreetAddress, Station.City "
				+ "FROM jgrimes7.Reservation JOIN jgrimes7.Vehicle ON Reservation.VehicleID = Vehicle.VehicleID JOIN jgrimes7.Driver ON "
				+ "Vehicle.DriverID = Driver.DriverID JOIN jgrimes7.Charger ON Reservation.ChargerID = Charger.ChargerID JOIN jgrimes7.Station ON "
				+ "Charger.StationID = Station.StationID WHERE Driver.DriverID = " + driverID;

		String headerFormat = "%-6s %-15s %-10s %-10s %-6s %-16s %-17s %-18s %-22s %-12s%n";
		String format = "%-6d %-15s %-10s %-10s %-6d %-16s %-17s %-18s %-22s %-12s%n";
		Set<Integer> foundReservationIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			while (rs.next()) {
				if (!found) {
					found = true;
					System.out.printf(headerFormat, "ID", "Driver", "Make", "Model", "Year", "Charger Model",
							"Start Time", "Station", "Street Address", "City");
				}
				foundReservationIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5),
						rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getString(10));
			}
			stmt.close();
			if (!found) {
				System.out.println("No reservations found for that driver");
				return;
			}
		} catch (SQLException e) {
			handleDBErrors(e);
		}
		System.out.println("Enter reservationID you would like to remove");
		int reservationID = 0;
		while (true) {
			reservationID = getUserInt(userInputScanner);
			if (foundReservationIDs.contains(reservationID)) {
				break;
			}
			System.out.println("Enter valid reservation ID");
		}

		query = "DELETE FROM jgrimes7.Reservation WHERE ReservationID = " + reservationID;
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			System.out.println("Reservation successfully deleted");
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}

	/*---------------------------------------------------------------------
	|  Method handleStartChargingSession
	|
	|  Purpose: This method serves to start a session for a reservation or a walkup visit
	|			at a station. The user is prompted to input their email, license plate,
	|			and if the session is a reservation or a walkup. The rate is gathered
	|			from the users plan for that car's connectorType, and a session is started
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A charging session for a vehicle will be started at a station's charger.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleStartChargingSession(Connection dbconn, Scanner userInputScanner) {
		System.out.println("Enter email");
		String email = getUserString(userInputScanner);
		int driverID = findDriverByEmail(dbconn, email);
		if (driverID == 0) {
			System.out.println("No driver found with that email");
			return;
		}

		System.out.println("Enter license plate");
		String licensePlate = getUserString(userInputScanner);
		int vehicleID = findVehicleFromPlateAndDriver(dbconn, licensePlate, driverID);
		if (vehicleID == 0) {
			System.out.println("No vehicle found under that license plate");
			return;
		}

		int chargerID = 0;
		Integer chosenResID = null;

		System.out.println("Is current session a reservation? (y/n)");
		String choice = null;
		while (true) {
			choice = getUserString(userInputScanner).toLowerCase();
			if (choice.equals("y") || choice.equals("n")) {
				break;
			}
			System.out.println("Please enter valid option (y/n)");
		}

		// previous reservation
		if (choice.equals("y")) {
			String query = "SELECT Reservation.ReservationID, Charger.ChargerID, Charger.ModelName, "
					+ "TO_CHAR(Reservation.StartTime, 'YYYY-MM-DD HH24:MI'), "
					+ "TO_CHAR(Reservation.EndTime, 'HH24:MI') "
					+ "FROM jgrimes7.Reservation JOIN jgrimes7.Charger ON Reservation.ChargerID = Charger.ChargerID "
					+ "WHERE Reservation.VehicleID = " + vehicleID + " AND Reservation.StartTime <= SYSDATE "
					+ "AND Reservation.EndTime > SYSDATE " + "ORDER BY Reservation.StartTime";
			Set<Integer> foundReservationIDs = new HashSet<>();
			boolean found = false;
			try {
				Statement stmt = dbconn.createStatement();
				ResultSet rs = stmt.executeQuery(query);
				while (rs.next()) {
					if (!found) {
						System.out.printf("%-6s %-8s %-8s %-17s %-5s%n", "ID", "Charger", "Model", "Start", "End");
						found = true;
					}
					foundReservationIDs.add(rs.getInt(1));
					System.out.printf("%-6d %-8d %-8s %-17s %-5s%n", rs.getInt(1), rs.getInt(2), rs.getString(3),
							rs.getString(4), rs.getString(5));
				}
				stmt.close();
			} catch (SQLException e) {
				handleDBErrors(e);
				return;
			}
			if (!found) {
				System.out.println("No reservations are active for that vehicle right now");
				return;
			}
			System.out.println("Enter the reservation ID you would like to use");
			while (true) {
				chosenResID = getUserInt(userInputScanner);
				if (foundReservationIDs.contains(chosenResID)) {
					break;
				}
				System.out.println("Please enter valid ID from list");
			}
			String chargerQuery = "SELECT ChargerID FROM jgrimes7.Reservation WHERE ReservationID = " + chosenResID;
			try {
				Statement stmt = dbconn.createStatement();
				ResultSet rs = stmt.executeQuery(chargerQuery);
				if (rs.next()) {
					chargerID = rs.getInt(1);
				}
				stmt.close();
			} catch (SQLException e) {
				handleDBErrors(e);
				return;
			}

			// walkup
		} else {
			chargerID = chargerWalkUp(dbconn, userInputScanner, vehicleID);
			if (chargerID < 0) {
				return;
			}
		}
		double rate = getDriverRateAtCharger(dbconn, driverID, chargerID);
		if (rate < 0) {
			System.out.println("Couldn't get valid rate");
			return;
		}

		String query = "INSERT INTO jgrimes7.ChargingSession (ChargingSessionID, ChargerID, VehicleID, ReservationID, StartTime, EndTime, EnergyDelivered, RecordedRate) "
				+ "VALUES (jgrimes7.session_seq.NEXTVAL, " + chargerID + ", " + vehicleID + ", " + chosenResID
				+ ", SYSDATE, NULL, NULL, " + rate + ")";
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			stmt.close();
			System.out.println("Session started");
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	// can only be one active charging session at a time PER vehicle, therefore
	// entering license plate for vehicle yields exactly one(trigger enforced)
	// result
	/*---------------------------------------------------------------------
	|  Method handleEndChargingSession
	|
	|  Purpose: This method serves to end an active charging session.
	|			It will prompt the user to input the license plate of the car charging
	|			and specify how much energy was delivered during its session.
	|			The session will end and the customer will be billed based on their plan.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: An active charging session will end, and a new bill will be
	|				   recorded for that user.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: 
	*-------------------------------------------------------------------*/
	private static void handleEndChargingSession(Connection dbconn, Scanner userInputScanner) {
		System.out.println("Enter license plate");
		String licensePlate = getUserString(userInputScanner);

		int sessionID = 0;
		double rate = 0;
		String query = "SELECT ChargingSession.ChargingSessionID, ChargingSession.RecordedRate "
				+ "FROM jgrimes7.ChargingSession JOIN jgrimes7.Vehicle ON ChargingSession.VehicleID = Vehicle.VehicleID "
				+ "WHERE UPPER(Vehicle.LicensePlate) = UPPER('" + licensePlate + "') "
				+ "AND ChargingSession.EndTime IS NULL";
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				sessionID = rs.getInt(1);
				rate = rs.getDouble(2);
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		if (sessionID == 0) {
			System.out.println("No active charging session for that license plate");
			return;
		}

		System.out.println("Enter energy delivered(in kWh)");
		double energyDelievered = getUserDouble(userInputScanner);

		double amount = Math.round(energyDelievered * rate * 100) / 100.0;

		query = "UPDATE jgrimes7.ChargingSession SET EndTime = SYSDATE, EnergyDelivered = " + energyDelievered
				+ " WHERE ChargingSessionID = " + sessionID;
		String insertQuery = "INSERT INTO jgrimes7.Billing (BillingID, Amount, IssueDate, PaymentDate, ChargingSessionID) "
				+ "VALUES (jgrimes7.billing_seq.NEXTVAL, " + amount + ", SYSDATE, NULL, " + sessionID + ")";

		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			stmt.execute(insertQuery);
			stmt.close();
			System.out.println("Session ended. Charge of $" + amount + " created");
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	/*---------------------------------------------------------------------
	|  Method handleRecordPayment
	|
	|  Purpose: This method serves to handle the payment for one user. 
	|			They will be prompted for their email, and all billing records associated with
	|			that customer will be displayed to them. They will then select(if any)
	|			the bill they would like to pay.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A specified bill for a customer will be marked as paid.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleRecordPayment(Connection dbconn, Scanner userInputScanner) {
		// driver to vehicle to cs to billing
		System.out.println("Please enter email");
		String email = getUserString(userInputScanner);
		int driverID = findDriverByEmail(dbconn, email);
		if (driverID == 0) {
			System.out.println("No driver found associated with that email");
			return;
		}
		String headerFormat = "%-10s %-12s %-17s %-17s %10s%n";
		String format = "%-10d %-12s %-17s %-17s %10.2f%n";
		String query = "SELECT Billing.BillingID, Vehicle.Model, TO_CHAR(ChargingSession.StartTime, 'YYYY-MM-DD HH24:MI'), "
				+ "TO_CHAR(ChargingSession.EndTime, 'YYYY-MM-DD HH24:MI'), Billing.Amount FROM jgrimes7.Billing JOIN jgrimes7.ChargingSession ON Billing.ChargingSessionID = ChargingSession.ChargingSessionID "
				+ "JOIN jgrimes7.Vehicle ON ChargingSession.VehicleID = Vehicle.VehicleID WHERE Vehicle.DriverID = "
				+ driverID + " AND Billing.PaymentDate IS NULL ORDER BY ChargingSession.StartTime";
		Set<Integer> foundBillingIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			boolean found = false;
			ResultSet rs = stmt.executeQuery(query);
			while (rs.next()) {
				if (!found) {
					found = true;
					System.out.printf(headerFormat, "BillingID", "Model", "Start Time", "End Time", "Amount");
				}
				foundBillingIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
						rs.getDouble(5));
			}
			stmt.close();
			if (!found) {
				System.out.println("No unpaid charges found for driver");
				return;
			}
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		int selectedBillingID = 0;
		System.out.println("Please enter ID of payment you would like to fulfill");
		while (true) {
			selectedBillingID = getUserInt(userInputScanner);
			if (foundBillingIDs.contains(selectedBillingID)) {
				break;
			}
			System.out.println("Please enter valid payment ID");
		}

		query = "UPDATE jgrimes7.Billing SET PaymentDate = SYSDATE WHERE BillingID = " + selectedBillingID;
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			stmt.close();
			System.out.println("Payment successfully received");
		} catch (SQLException e) {
			handleDBErrors(e);
		}

	}

	/*---------------------------------------------------------------------
	|  Method handleUpdateChargingRates
	|
	|  Purpose: This method serves to allow for the updating of an existing pricing plan
	|			for the EV Network. The user is prompted what type of plan they would
	|			like to change, and the connector rate within that plan they would like
	|			to adjust.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A specified plan and its connector rate will be updated
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: 
	*-------------------------------------------------------------------*/
	private static void handleUpdateChargingRates(Connection dbconn, Scanner userInputScanner) {
		// use choice as primary key in plans table
		System.out.println("Update pricing plan");
		System.out.println("1. Pay-As-You-Go");
		System.out.println("2. Monthly");
		System.out.println("3. Fleet");
		int choice;
		while (true) {
			choice = getUserInt(userInputScanner);
			if (choice > 0 && choice < 4) {
				break;
			}
			System.out.println("Enter valid option");
		}
		System.out.println("Update price");
		System.out.println("1. Level 2");
		System.out.println("2. DC Fast");
		int typeChoice = 1;
		while (true) {
			typeChoice = getUserInt(userInputScanner);
			if (typeChoice > 0 && typeChoice < 3) {
				break;
			}
			System.out.println("Enter valid option");
		}
		String target = "ppKwLevel2";
		if (typeChoice == 2) {
			target = "ppKwDCFast";
		}

		System.out.println("Enter adjusted rate for " + target);
		double updatedCost = getUserDouble(userInputScanner);

		String query = "UPDATE jgrimes7.PLAN SET " + target + " = " + updatedCost + " WHERE PlanID = " + choice;
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			System.out.println(target + " rate updated");
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}

	/*---------------------------------------------------------------------
	|  Method handleOpenTicket
	|
	|  Purpose: This method serves to open a new maintenance ticket for a specified charger.
	|			The user will be prompted to input the city, then station, the charger that is
	|			having issues, and the issues it is having. 
	|			As well as what technician in that area should be assigned to it.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A maintenance ticket for a specified charger will be created under a specified technician.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleOpenTicket(Connection dbconn, Scanner userInputScanner) {
		System.out.println("Enter the city of the charger that needs repair");
		String city = getUserString(userInputScanner);
		String query = "SELECT Charger.ChargerID, Station.Name, Station.StreetAddress, Charger.ModelName, Charger.ChargingLevel "
				+ "FROM jgrimes7.Charger JOIN jgrimes7.Station ON Charger.StationID = Station.StationID WHERE UPPER(Station.City) = UPPER('"
				+ city + "') " + "ORDER BY Station.Name, Charger.ChargerID";
		Set<Integer> foundChargerIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			while (rs.next()) {
				if (foundChargerIDs.isEmpty()) {
					System.out.printf("%-4s %-20s %-20s %-8s %-8s%n", "ID", "Station", "Address", "Model", "Level");
				}
				foundChargerIDs.add(rs.getInt(1));
				System.out.printf("%-4d %-20s %-20s %-8s %-8s%n", rs.getInt(1), rs.getString(2), rs.getString(3),
						rs.getString(4), rs.getString(5));
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		if (foundChargerIDs.isEmpty()) {
			System.out.println("No chargers found in that city");
			return;
		}
		System.out.println("Enter the ID of the charger that needs repair");
		int chargerID;
		while (true) {
			chargerID = getUserInt(userInputScanner);
			if (foundChargerIDs.contains(chargerID)) {
				break;
			}
			System.out.println("Enter a valid charger ID from the list");
		}

		System.out.println("Enter issue with charger");
		String issue = getUserString(userInputScanner);

		System.out.println("Available technicians from " + city);
		query = "SELECT TechnicianID, Name, City, PhoneNumber FROM jgrimes7.Technician WHERE UPPER(City) = UPPER('"
				+ city + "')";
		Set<Integer> foundTechnicianIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			String headerFormat = "%-14s %-20s %-12s %-14s%n";
			String format = "%-14d %-20s %-12s %-14s%n";
			boolean found = false;
			while (rs.next()) {
				if (!found) {
					System.out.printf(headerFormat, "TechnicianID", "Name", "City", "PhoneNumber");
					found = true;
				}
				foundTechnicianIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4));
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		System.out.println("Please enter the ID of the technician you wish to add to the ticket");
		int choice = 0;
		while (true) {
			choice = getUserInt(userInputScanner);
			if (foundTechnicianIDs.contains(choice)) {
				break;
			}
			System.out.println("Please enter valid technician ID");
		}

		query = "INSERT INTO jgrimes7.MaintenanceTicket (TicketID, TechnicianID, ChargerID, OpenTime, ResolutionTime, RepairNotes, IssueCategory) "
				+ "VALUES (jgrimes7.ticket_seq.NEXTVAL, " + choice + ", " + chargerID + ", SYSDATE, NULL, NULL, '"
				+ issue + "')";
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			System.out.println("Maintenance Ticket successfully created");
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}

	/*---------------------------------------------------------------------
	|  Method handleCloseTicket
	|
	|  Purpose: This method serves to close an existing maintenance ticket.
	|			The user will be prompted to enter the ID of the ticket
	|			they wish to close, what time they wish to mark it as resolved,
	|			and the repair notes of that ticket.
	|						
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: A specified maintenance ticket will be closed, with a provided time and repair notes.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleCloseTicket(Connection dbconn, Scanner userInputScanner) {
		String query = "SELECT MaintenanceTicket.TicketID, Station.Name, Charger.ChargerID, Charger.ModelName, "
				+ "MaintenanceTicket.IssueCategory, Technician.Name, TO_CHAR(MaintenanceTicket.OpenTime, 'YYYY-MM-DD HH24:MI') "
				+ "FROM jgrimes7.MaintenanceTicket join jgrimes7.Charger on MaintenanceTicket.ChargerID = Charger.ChargerID "
				+ "JOIN jgrimes7.Station ON Charger.StationID = Station.StationID "
				+ "JOIN jgrimes7.Technician ON MaintenanceTicket.TechnicianID = Technician.TechnicianID "
				+ "WHERE MaintenanceTicket.ResolutionTime IS NULL " + "ORDER BY MaintenanceTicket.OpenTime";
		String format = "%-8s %-20s %-8s %-8s %-18s %-18s %-17s%n";
		Set<Integer> foundTicketIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			while (rs.next()) {
				if (!found) {
					found = true;
					System.out.printf(format, "Ticket", "Station", "Charger", "Model", "Issue", "Technician", "Opened");
				}
				foundTicketIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5),
						rs.getString(6), rs.getString(7));
			}
			stmt.close();
			if (!found) {
				System.out.println("No unresolved maintenance tickets");
				return;
			}
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		System.out.println("Enter the ID of the ticket you want to resolve");
		int ticketID;
		while (true) {
			ticketID = getUserInt(userInputScanner);
			if (foundTicketIDs.contains(ticketID)) {
				break;
			}
			System.out.println("Enter a valid ticket ID from the list");
		}
		System.out.println("1. Specify resolution time");
		System.out.println("2. Mark resolved now");
		int choice = 1;
		while (true) {
			choice = getUserInt(userInputScanner);
			if (choice > 0 && choice < 3) {
				break;
			}
			System.out.println("Enter valid option");
		}
		String dateResolved = null;
		if (choice == 1) {
			System.out.println("Enter resolution date and time (yyyy-MM-dd HH:mm)");
			dateResolved = "TO_DATE('" + getUserString(userInputScanner) + "', 'YYYY-MM-DD HH24:MI')";
		} else {
			dateResolved = "SYSDATE";
		}

		System.out.println("Enter repair notes");
		String notes = getUserString(userInputScanner).trim();

		query = "UPDATE jgrimes7.MaintenanceTicket SET ResolutionTime = " + dateResolved + ", RepairNotes = '" + notes
				+ "' WHERE TicketID = " + ticketID;
		try {
			Statement stmt = dbconn.createStatement();
			stmt.executeUpdate(query);
			stmt.close();
			System.out.println("Ticket resolved");
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}

	/*---------------------------------------------------------------------
	|  Method handleQuery1
	|
	|  Purpose: This method serves to show charger usage at given station over
	|			a date range. The user will select a station and a range of dates, and each
	|			charger's completed sessions, energy delivered, and utilization
	|			percentage within that range will be listed.
	|
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: Usage for every charger at the station will be printed over the given date range.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleQuery1(Connection dbconn, Scanner userInputScanner) {
		String query = "SELECT StationID, Name, City FROM jgrimes7.Station ORDER BY StationID";
		Set<Integer> foundStationIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			while (rs.next()) {
				if (foundStationIDs.isEmpty()) {
					System.out.printf("%-4s %-25s %-12s%n", "ID", "Station", "City");
				}
				foundStationIDs.add(rs.getInt(1));
				System.out.printf("%-4d %-25s %-12s%n", rs.getInt(1), rs.getString(2), rs.getString(3));
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
			return;
		}
		if (foundStationIDs.isEmpty()) {
			System.out.println("No stations found");
			return;
		}
 
		System.out.println("Enter station ID");
		int stationID;
		while (true) {
			stationID = getUserInt(userInputScanner);
			if (foundStationIDs.contains(stationID)) {
				break;
			}
			System.out.println("Enter a valid station ID from the list");
		}
		System.out.println("Enter first day of range (yyyy-MM-dd)");
		String startDateResolved = "TO_DATE('" + getUserString(userInputScanner) + "', 'YYYY-MM-DD HH24:MI')";
		System.out.println("Enter last day of range (yyyy-MM-dd)");
		String endDateResolved = "TO_DATE('" + getUserString(userInputScanner) + "', 'YYYY-MM-DD HH24:MI')";
		
		query = "SELECT Charger.ChargerID, Charger.ModelName, Charger.ChargingLevel, COUNT(ChargingSession.ChargingSessionID), "
				+ "SUM(ChargingSession.EnergyDelivered), "
				+ "SUM(ChargingSession.EndTime - ChargingSession.StartTime) / (" + endDateResolved + " - " + startDateResolved
				+ ") * 100 "
				+ "FROM jgrimes7.Charger LEFT JOIN jgrimes7.ChargingSession ON Charger.ChargerID = ChargingSession.ChargerID "
				+ "AND ChargingSession.StartTime >= " + startDateResolved + " AND ChargingSession.EndTime < " + endDateResolved
				+ " WHERE Charger.StationID = " + stationID
				+ " GROUP BY Charger.ChargerID, Charger.ModelName, Charger.ChargingLevel ORDER BY Charger.ChargerID";
 
		String headerFormat = "%-8s %-8s %-8s %8s %10s %13s%n";
		String format = "%-8d %-8s %-8s %8d %10.2f %13.2f%n";
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			System.out.printf(headerFormat, "Charger", "Model", "Level", "Sessions", "kWh", "Utilization %");
			
			while (rs.next()) {
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4),
						rs.getDouble(5), rs.getDouble(6));
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}
 
	/*---------------------------------------------------------------------
	|  Method handleQuery2
	|
	|  Purpose: This method serves to list all drivers with unpaid charges, their email
	|			the total they owe, and the date of their most recent
	|			completed charging session.
	|
	|  Pre-condition: Connection to database should be valid
	|
	|  Post-condition: Every driver with an unpaid charge will be printed.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleQuery2(Connection dbconn, Scanner userInputScanner) {
		
		String query = "SELECT Driver.Name, Driver.Email, "
				+ "SUM(CASE WHEN Billing.PaymentDate IS NULL THEN Billing.Amount ELSE 0 END), "
				+ "TO_CHAR(MAX(ChargingSession.EndTime), 'YYYY-MM-DD') "
				+ "FROM jgrimes7.Driver JOIN jgrimes7.Vehicle ON Driver.DriverID = Vehicle.DriverID "
				+ "JOIN jgrimes7.ChargingSession ON Vehicle.VehicleID = ChargingSession.VehicleID "
				+ "LEFT JOIN jgrimes7.Billing ON ChargingSession.ChargingSessionID = Billing.ChargingSessionID "
				+ "WHERE ChargingSession.EndTime IS NOT NULL "
				+ "GROUP BY Driver.DriverID, Driver.Name, Driver.Email "
				+ "HAVING COUNT(CASE WHEN Billing.PaymentDate IS NULL THEN Billing.BillingID END) > 0 "
				+ "ORDER BY Driver.Name";
 
		String headerFormat = "%-20s %-30s %10s %-12s%n";
		String format = "%-20s %-30s %10.2f %-12s%n";
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			while (rs.next()) {
				if (!found) {
					found = true;
					System.out.printf(headerFormat, "Name", "Email", "Owed", "Last Session");
				}
				System.out.printf(format, rs.getString(1), rs.getString(2), rs.getDouble(3), rs.getString(4));
			}
			stmt.close();
			if (!found) {
				System.out.println("No drivers have unpaid charges");
			}
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}
 
	/*---------------------------------------------------------------------
	|  Method handleQuery3
	|
	|  Purpose: This method serves to list, for each charger model, the number
	|			of tickets opened in the past twelve months and the average
	|			resolution time in hours of those tickets that have been resolved.
	|
	|  Pre-condition: Connection to database should be valid
	|
	|  Post-condition: Every charger model will be printed, most tickets first.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleQuery3(Connection dbconn, Scanner userInputScanner) {
		
		String query = "SELECT Charger.ModelName, COUNT(MaintenanceTicket.TicketID), "
				+ "ROUND(AVG((MaintenanceTicket.ResolutionTime - MaintenanceTicket.OpenTime) * 24), 2) "
				+ "FROM jgrimes7.Charger LEFT JOIN jgrimes7.MaintenanceTicket ON Charger.ChargerID = MaintenanceTicket.ChargerID "
				+ "AND MaintenanceTicket.OpenTime >= ADD_MONTHS(SYSDATE, -12) AND MaintenanceTicket.OpenTime <= SYSDATE "
				+ "GROUP BY Charger.ModelName ORDER BY COUNT(MaintenanceTicket.TicketID) DESC, Charger.ModelName";
 
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			System.out.printf("%-8s %8s %10s%n", "Model", "Tickets", "Average Hours To Resolve");
			while (rs.next()) {
				System.out.printf("%-8s %8d %10s%n", rs.getString(1), rs.getInt(2), rs.getString(3));
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}
 
	/*---------------------------------------------------------------------
	|  Method handleQuery4
	|
	|  Purpose: This method serves to list drivers who have not started a
	|			charging session within a number of months given by the
	|			user
	|
	|  Pre-condition: Connection to database should be valid
	|				  userInputScanner should be valid and wired to system.in
	|
	|  Post-condition: Every driver that has not started a session in the 
	|				   given timeframe will be printed.
	|
	|  Parameters: dbconn, the active connection to the database
	|			   userInputScanner, the scanner to receive input from user
	|
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleQuery4(Connection dbconn, Scanner userInputScanner) {
		System.out.println("Enter the amounts of months without starting a charging session to consider a driver inactive");
		int months = getUserInt(userInputScanner);
 
		String query = "SELECT Driver.Name, Driver.Email, Plan.PlanName, TO_CHAR(MAX(ChargingSession.StartTime), 'YYYY-MM-DD') "
				+ "FROM jgrimes7.Driver JOIN jgrimes7.Plan ON Driver.PlanID = Plan.PlanID "
				+ "LEFT JOIN jgrimes7.Vehicle ON Driver.DriverID = Vehicle.DriverID "
				+ "LEFT JOIN jgrimes7.ChargingSession ON Vehicle.VehicleID = ChargingSession.VehicleID "
				+ "GROUP BY Driver.DriverID, Driver.Name, Driver.Email, Plan.PlanName "
				+ "HAVING MAX(ChargingSession.StartTime) IS NULL OR MAX(ChargingSession.StartTime) < ADD_MONTHS(SYSDATE, -("
				+ months + ")) ORDER BY Driver.Name";
 
		String format = "%-20s %-30s %-16s %-12s%n";
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			while (rs.next()) {
				if (!found) {
					found = true;
					System.out.printf(format, "Name", "Email", "Plan", "Last Session");
				}
				System.out.printf(format, rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
			}
			stmt.close();
			if (!found) {
				System.out.println("No inactive drivers found");
			}
		} catch (SQLException e) {
			handleDBErrors(e);
		}
	}

	/*---------------------------------------------------------------------
	|  Method findDriverByEmail
	|
	|  Purpose: This method serves to find an existing driverID within the database
	|			from a provided email
	|						
	|  Pre-condition: Connection to database should be valid
	|
	|  Post-condition: A driverID tied to the input email will be returned(if there is one)
	|
	|  Parameters: dbconn, the active connection to the database
	|			   email, the provided email from the user
	|     
	|  Returns: int of the driverID associated with the email
	*-------------------------------------------------------------------*/
	private static int findDriverByEmail(Connection dbconn, String email) {
		ResultSet rs = null;
		String query = "select DriverID from jgrimes7.Driver where email = '" + email + "'";
		Statement stmt = null;
		int driverID = 0;
		try {
			stmt = dbconn.createStatement();
			rs = stmt.executeQuery(query);
			if (rs.next()) {
				driverID = rs.getInt("DriverID");
			}
			stmt.close();

		} catch (SQLException e) {

			e.printStackTrace();
		}
		return driverID;
	}

	/*---------------------------------------------------------------------
	|  Method findVehicleFromPlateAndDriver
	|
	|  Purpose: This method serves to find a vehicleID from a provided licenseplate and driverID
	|						
	|  Pre-condition: Connection to database should be valid
	|				  driverID should be non-negative,
	|
	|  Post-condition: A vehicleID tied to the provided driverID and licensePlate will be returned(if there is one)
	|
	|  Parameters: dbconn, the active connection to the database
	|			   licensePlate, the licensePlate of the vehicle in question
	|			   driverID, the driverID provided to identify the vehicle
	|     
	|  Returns: the vehicleID of the associated licensePlate and driverID.
	*-------------------------------------------------------------------*/
	private static int findVehicleFromPlateAndDriver(Connection dbConn, String licensePlate, int driverID) {
		int vehicleID = 0;
		String query = "SELECT VehicleID FROM jgrimes7.Vehicle WHERE UPPER(LicensePlate) = UPPER('" + licensePlate
				+ "') AND DriverID = " + driverID;
		try {
			Statement stmt = dbConn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				vehicleID = rs.getInt(1);
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}
		return vehicleID;
	}

	/*---------------------------------------------------------------------
	|  Method findConnectorTypeFromVehicleID
	|
	|  Purpose: This method serves to find the connector type of a vehicle
	|			from its provided vehicleID
	|						
	|  Pre-condition: Connection to database should be valid
	|				  vehicleID should be non negative
	|
	|  Post-condition: The connectorType of the specified vehicle will be returned
	|
	|  Parameters: dbconn, the active connection to the database
	|			   vehicleID, the ID of the vehicle in question
	|     
	|  Returns: The connectorType of the vehicle
	*-------------------------------------------------------------------*/
	private static String findConnectorTypeFromVehicleID(Connection dbConn, int vehicleID) {
		String connectorType = null;
		String query = "Select ConnectorType from jgrimes7.Vehicle WHERE vehicleID = " + vehicleID;
		try {
			Statement stmt = dbConn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				connectorType = rs.getString("ConnectorType");
			}
			stmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return connectorType;
	}

	/*---------------------------------------------------------------------
	|  Method chargerWalkUp
	|
	|  Purpose: This method serves to handle a session walk up without a reservation.
	|			The user will input the city they are in, and show all compatible connectorTypes
	|			within that city which work with their car. They will select a specific
	|			charger to use, and the ID of the chosen charger will be returned.
	|						
	|  Pre-condition: connection to database should be valid
	|				  userInputScanner should be valid and wired to System.in
	|				  vehicleID should be non negative
	|
	|  Post-condition: the ID of a selected charger customer plans to immediately use
	|				   will be returned.
	|
	|  Parameters: dbconn, the connection to the database
	|			   userInputScanner, the scanner to gather input from the user
	|			   vehicleID, the id of the vehicle the customer plans to charge
	|     
	|  Returns: the chargerID of the selected charger
	*-------------------------------------------------------------------*/
	private static int chargerWalkUp(Connection dbconn, Scanner userInputScanner, int vehicleID) {
		String connectorType = findConnectorTypeFromVehicleID(dbconn, vehicleID);
		System.out.println("Enter the city you are in");
		String city = userInputScanner.nextLine();
		String query = "SELECT Charger.chargerID, Name, StreetAddress, City, ChargingLevel, MaxPowerOutput, ModelName from jgrimes7.Station join jgrimes7.Charger on station.stationid = charger.stationid "
				+ "where UPPER(station.city) = UPPER('" + city + "') AND UPPER(charger.ConnectorType) = UPPER('"
				+ connectorType + "')";
		Set<Integer> foundChargerIDs = new HashSet<>();
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			String headerFormat = "%-4s %-20s %-20s %-10s %-8s %6s %-8s%n";
			String format = "%-4d %-20s %-20s %-10s %-8s %6.1f %-8s%n";
			while (rs.next()) {
				if (foundChargerIDs.isEmpty()) {
					System.out.printf(headerFormat, "ID", "Station", "Address", "City", "Level", "kW", "Model");
				}
				foundChargerIDs.add(rs.getInt(1));
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
						rs.getString(5), rs.getDouble(6), rs.getString(7));
			}
			stmt.close();

			if (foundChargerIDs.isEmpty()) {
				System.out.println("No compatible chargers found in city");
				return -1;
			}

			System.out.println("Enter ID of charger you would like to use");
			while (true) {
				int chosenChargerId = getUserInt(userInputScanner);
				if (foundChargerIDs.contains(chosenChargerId)) {
					return chosenChargerId;
				}
				System.out.println("Enter a valid charger ID from the selected city");
			}
		} catch (SQLException e) {
			handleDBErrors(e);
		}
		return -1;
	}

	/*---------------------------------------------------------------------
	|  Method getDriverRateAtCharger
	|
	|  Purpose: This method serves to get the rate a driver has to pay at a specific charger.
	|			It looks at the drivers plan, then at the charger, then returns
	|			the users rate at the chargers charginglevel.
	|						
	|  Pre-condition: connection to database should be valid
	|				  driverID should be non negative
	|				  chargerID should be non negative
	|
	|  Post-condition: The users rate for a chargers charging level will be returned.
	|
	|  Parameters: dbconn, the connection to the database
	|			   driverID, the ID of the driver who is trying to use a charger
	|			   chargerID, the ID of the charger about to be used
	|     
	|  Returns: the users rate for the charger they are about to use.
	*-------------------------------------------------------------------*/
	private static double getDriverRateAtCharger(Connection dbconn, int driverID, int chargerID) {
		double levelTwo = 0.0;
		double dcFast = 0.0;
		String query = "SELECT Plan.ppKwLevel2, Plan.ppKwDCFast "
				+ "FROM jgrimes7.Driver JOIN jgrimes7.Plan ON Driver.PlanID = Plan.PlanID " + "WHERE Driver.DriverID = "
				+ driverID;
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				levelTwo = rs.getDouble(1);
				dcFast = rs.getDouble(2);
			}
			stmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
		}

		String chargingLevel = null;
		query = "SELECT Charger.ChargingLevel from jgrimes7.Charger WHERE Charger.ChargerID = " + chargerID;
		try {
			Statement chargeStmt = dbconn.createStatement();
			ResultSet rs = chargeStmt.executeQuery(query);
			if (rs.next()) {
				chargingLevel = rs.getString(1);
			}
			chargeStmt.close();
		} catch (SQLException e) {
			handleDBErrors(e);
			return -1;
		}
		if (chargingLevel == null) {
			return -1;
		} else if (chargingLevel.equals("Level 2")) {
			return levelTwo;
		} else {
			return dcFast;
		}
	}

//	reservation_start_future - reservations must occur after present time. code -20000
//	reservation_hour_limit - driver has reached maximum reservation hours. code -20001
//	prevent_session_overlap - charging sessions cannot overlap. code -20002
//	charger_under_maintenance - charger is currently under maintenance. code -20003
//	connector_compatibility - connector types between charger and vehicle must match. code -20004
//	session_res_overlap - Charger is already reserved for another vehicle. code -20005
//	prevent_reservation_overlap - Reservations cannot overlap for the same charger. code -20006
//	res_connector_compatibility - Connector types between charger and vehicle must match. code -20007
//	reservation_under_maintenance - Charger is under maintenance. code -20008
//	prevent_maint_during_session - Cannot create maintenance ticket while charger is in use. code -20009
//	present_res_deletion - Cannot delete a past reservation. code -20010

	/*---------------------------------------------------------------------
	|  Method handleDBErrors
	|
	|  Purpose: This method serves to handle SQLExceptions caught by predefined triggers during table creation.
	|			Giving users more input as to why specific functionalities failed(i.e session overlap
	|			charger under maintenance, connectorType incompatibility etc)
	|						
	|  Pre-condition: None
	|
	|  Post-condition: An error message will be displayed for a specific error code received from 
	|				   pre-defined triggers.
	|
	|  Parameters: e, the SQLException that has been caught during program use.
	|     
	|  Returns: None
	*-------------------------------------------------------------------*/
	private static void handleDBErrors(SQLException e) {
		String msg = switch (e.getErrorCode()) {
		case 1 -> "That time slot or reservation is already taken";
		case 2290 -> "End time must be after the start time, on the same day";
		case 2291 -> "Referenced charger, vehicle or driver does not exist";
		case 2292 -> "That reservation has already been used for a charging session";
		case 20000 -> "Reservation start time must be in the future";
		case 20001 -> "Driver would exceed their plan's weekly reservation hours";
		case 20002 -> "Charging sessions cannot overlap for the same vehicle or charger";
		case 20003, 20008 -> "Charger is under maintenance";
		case 20004, 20007 -> "Vehicle and charger connector types must match";
		case 20005 -> "Charger is currently reserved for another vehicle";
		case 20006 -> "That time overlaps an existing reservation on this charger";
		case 20009 -> "Cannot open a ticket while the charger is in use";
		case 20010 -> "Cannot delete a past or current reservation";
		default -> e.getMessage();
		};
		System.out.println("Operation failed: " + msg);
	}
}
