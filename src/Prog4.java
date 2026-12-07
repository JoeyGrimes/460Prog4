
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

		String username = null;
		String password = null;

		//maybe we prompt for login here or we can do the thing from prog3 where we default to our login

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
		
		UserOption selectedOption = UserOption.getOptionFromNumber(selectedOptionNumber);

		return selectedOption;
	}

	private static int getUserInt(Scanner userInputScanner) {
		return -1;
	}

	private static String getUserString(Scanner userInputScanner) {
		return "Placeholder";
	}

	private static LocalDateTime getUserDateTime(Scanner userInputScanner) {
		return LocalDateTime.now();
	}

	private static void handleRegisterDriver(Connection dbconn, Scanner userInputScanner) {
		//prompt user for name, email, phone number
	}

	private static void handleRegisterVehicle(Connection dbconn, Scanner userInputScanner) {
		
	}

	private static void handleCreateReservation(Connection dbconn, Scanner userInputScanner) {
		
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
}	
