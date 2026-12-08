
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Scanner;


public class Prog4 {


	public enum UserOption {
        REGISTER_DRIVER(1, "Register a driver"),
        REGISTER_VEHICLE(2, "Register a vehicle"),
        CREATE_RESERVATION(3, "Create a reservation"),
        DELETE_RESERVATION(4, "Delete a reservation"),
        START_CHARGING_SESSION(5, "Start a charging session"),
        END_CHARGING_SESSION(6, "End a charging session"),
        RECORD_PAYMENT(7, "Record a payment"),
        UPDATE_CHARGING_RATE(8, "Update charging rates"),
        OPEN_TICKET(9, "Open a maintenance ticket"),
        CLOSE_TICKET(10, "Resolve a maintenance ticket"),
        QUERY1(11, "Query 1: Charger utilization"),
        QUERY2(12, "Query 2: Drivers with unpaid charges"),
        QUERY3(13, "Query 3: Tickets by charger model"),
        QUERY4(14, "Query 4: Custom query"),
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
		
		final String oracleURL = "jdbc:oracle:thin:@aloe.cs.arizona.edu:1521:oracle";
//		final String oracleURL =
//			    "jdbc:oracle:thin:@127.0.0.1:1522:oracle";
		

		String username = "jgrimes7";
		String password = "a9586";
		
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

			//we should probably be able to handle the sql error here instead of in each handler if we turn off autocommit
			// and catch each sql exception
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

	private static Connection getConnection(String url, String username, String password)
	{

		Connection dbconn = null;

		try {
            	dbconn = DriverManager.getConnection(url,username,password);

        } catch (SQLException e) {

                System.err.println("*** SQLException:  "
                    + "Could not open JDBC connection.");
                System.err.println("\tMessage:   " + e.getMessage());
                System.err.println("\tSQLState:  " + e.getSQLState());
                System.err.println("\tErrorCode: " + e.getErrorCode());
                System.exit(-1);

        }

		return dbconn;
	}

	private static UserOption menu(Scanner userInputScanner) {
		
		for (UserOption userOption: UserOption.values()) {
			System.out.println(Integer.toString(userOption.getOptionNumber()) + ". " + userOption.getOptionDescription());
		}

		System.out.println("Please enter in the option you wish to select: ");

		int selectedOptionNumber = getUserInt(userInputScanner);
		userInputScanner.nextLine();
		
		UserOption selectedOption = UserOption.getOptionFromNumber(selectedOptionNumber);

		return selectedOption;
	}

	private static int getUserInt(Scanner userInputScanner) {
		return userInputScanner.nextInt();
	}

	private static String getUserString(Scanner userInputScanner) {
		return "Placeholder";
	}

	private static LocalDateTime getUserDateTime(Scanner userInputScanner) {
		return LocalDateTime.now();
	}

	private static void handleRegisterDriver(Connection dbconn, Scanner userInputScanner) {
		//prompt user for name, email, phone number
		System.out.println("Enter name:");
		String name = userInputScanner.nextLine();
		System.out.println("Enter Email:");
		String email = userInputScanner.nextLine();
		System.out.println("Enter phone number(XXX-XXX-XXXX)");
		String phoneNumber = userInputScanner.nextLine();
		System.out.println("Please select a pricing plan:");
		int planID = 0;
		while(true) {
			System.out.println("1. Pay-As-You-Go");
			System.out.println("2. Monthly Member");
			System.out.println("3. Fleet");
			planID = userInputScanner.nextInt();
			userInputScanner.nextLine();
			if (planID == 1 || planID == 2 || planID == 3) {
				break;
			}
			System.out.println("Please enter valid plan option.");
		}
		
		String query = "INSERT INTO DRIVER (DriverID, Name, Email, PhoneNumber, PlanID) VALUES (driver_seq.NEXTVAL, '" + name + "', '" + email + "', '" + phoneNumber + "', " + planID + ")"; 
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			stmt.close();
			System.out.println("Driver successfully registered");
		} catch(SQLException e) {
			e.printStackTrace();
		}
		
	}

	private static void handleRegisterVehicle(Connection dbconn, Scanner userInputScanner) {
		//make model year license plate battery capacity conector type driver name
		System.out.println("Enter make:");
		String make = userInputScanner.nextLine();
		System.out.println("Enter Model:");
		String model = userInputScanner.nextLine();
		System.out.println("Enter Year");
		int year = userInputScanner.nextInt();
		userInputScanner.nextLine();
		System.out.println("Enter license plate");
		String licensePlate = userInputScanner.nextLine();
		System.out.println("Enter battery capacity");
		int batteryCapacity = userInputScanner.nextInt();
		userInputScanner.nextLine();
		String connectorType;
		while(true) {
			System.out.println("Enter Connector Type: J1772, CCS, NACS, CHAdeMO");
			connectorType = userInputScanner.nextLine();
			String input = connectorType.toUpperCase();
			if (input.equals("J1772") || input.equals("CCS") || input.equals("NACS") || input.equals("CHADEMO")){
				connectorType = input;
				break;
			}
			System.out.println("Please enter a valid connector type");
		}
		System.out.println("Please enter the driver email you want to tie the vehicle to");
		String email = userInputScanner.nextLine();
		ResultSet rs = null;
		try {
			int driverID = findDriverByEmail(dbconn, email);
			if (driverID == 0) {
				System.out.println("Driver not found with associated email");
				return;
			}
			String query = "INSERT INTO VEHICLE (VehicleID, Make, Model, Year, LicensePlate, BatteryCapacity, ConnectorType, DriverID) VALUES (vehicle_seq.NEXTVAL, '" + make + "', '" + model + "', " + year + ", '" + licensePlate + "', " + batteryCapacity + ", '" + connectorType + "', " + driverID + ")";
			Statement insertStmt = dbconn.createStatement();
			insertStmt.execute(query);
			insertStmt.close();
		} catch(SQLException e) {
			//can maybe make more verbose here based on caught exception
			e.printStackTrace();
			System.out.println("Issue with vehicle insertion. Please ensure driver email exists, or inputs are valid");
			return;
		}
		
		
	}

	private static void handleCreateReservation(Connection dbconn, Scanner userInputScanner) {
		System.out.println("----New Reservation----");
		System.out.println("Enter email");
		String email = userInputScanner.nextLine();
		int driverID = findDriverByEmail(dbconn, email);
		if (driverID == 0) {
			System.out.println("No driver found with that email");
			return;
		}
		System.out.println("Enter license plate");
		String licensePlate = userInputScanner.nextLine();
		int vehicleID = findVehicleFromPlateAndDriver(dbconn, licensePlate,driverID);
		if(vehicleID == 0) {
			System.out.println("No vehicle found under that license plate");
			return;
		}
		
		String connectorType = findConnectorTypeFromVehicleID(dbconn, vehicleID);
	
		System.out.println("Enter city to to make reservation");
		String city = userInputScanner.nextLine();
		
		String query = "SELECT Charger.chargerID, Name, StreetAddress, City, ChargingLevel, MaxPowerOutput, ModelName from station join charger on station.stationid = charger.stationid "
				+ "where UPPER(station.city) = UPPER('" + city + "') AND charger.ConnectorType = UPPER('" + connectorType + "')" ;
		try {
			Statement stmt = dbconn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			boolean found = false;
			String headerFormat = "%-4s %-20s %-20s %-10s %-8s %6s %-8s%n";
			String format = "%-4d %-20s %-20s %-10s %-8s %6.1f %-8s%n";
			
			while(rs.next()) {
				if (!found) {
					System.out.printf(headerFormat, "ID", "Station", "Address", "City", "Level", "kW", "Model");
				}
				found = true;
				System.out.printf(format, rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getDouble(6), rs.getString(7));
			}
			if (!found) {
				System.out.println("No chargers found in given city");
			}
		} catch (SQLException e) {
			handleDBErrors(e);
		}
		
		System.out.println("Enter charger ID you wish to create a reservation for");
		int chargerID = userInputScanner.nextInt();
		userInputScanner.nextLine();
		
		System.out.println("Enter date (yyyy-MM-dd)");
		String date = userInputScanner.nextLine().trim();
		System.out.println("Enter start time (HH:mm)");
		String start = userInputScanner.nextLine().trim();
		query = "INSERT INTO Reservation (ReservationID, ChargerID, VehicleID, StartTime) VALUES (reservation_seq.NEXTVAL, "
				+ "" + chargerID + ", " + vehicleID + ", TO_DATE('" + date + " " + start + "', 'YYYY-MM-DD HH24:MI'))";
		try {
			Statement stmt = dbconn.createStatement();
			stmt.execute(query);
			System.out.println("Reservation successfully reserved");
		} catch(SQLException e) {
			handleDBErrors(e);
		}
		
		
	}

	private static void handleDeleteReservation(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleStartChargingSession(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleEndChargingSession(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleRecordPayment(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleUpdateChargingRates(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleOpenTicket(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleCloseTicket(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleQuery1(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleQuery2(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleQuery3(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleQuery4(Connection dbconn, Scanner userInputScanner) {
		
	}
	
	
	private static int findDriverByEmail(Connection dbconn, String email) {
		ResultSet rs = null;
		String query = "select DriverID from Driver where email = '" + email + "'"; 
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
	
	private static int findVehicleFromPlateAndDriver(Connection dbConn, String licensePlate, int DriverID) {
		String lowerLicense = licensePlate.toLowerCase();
		int vehicleID = 0;
		try {
			String query = "SELECT VehicleID From Vehicle WHERE LicensePlate = '" + lowerLicense + "' AND DriverID = '" + DriverID + "'"; 
			Statement stmt = dbConn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				vehicleID = rs.getInt("VehicleID");
			}
			stmt.close();
		} catch(SQLException e) {
		System.out.println("No vehicle with that license plate registered under that driver ID");
		}
		return vehicleID;
	}
	
	private static String findConnectorTypeFromVehicleID(Connection dbConn, int vehicleID) {
		String connectorType = null;
		String query = "Select ConnectorType from Vehicle WHERE vehicleID = " + vehicleID;
		try {
			Statement stmt = dbConn.createStatement();
			ResultSet rs = stmt.executeQuery(query);
			if (rs.next()) {
				connectorType = rs.getString("ConnectorType");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return connectorType;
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

	private static void handleDBErrors(SQLException e) {
	    String msg = switch (e.getErrorCode()) {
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
