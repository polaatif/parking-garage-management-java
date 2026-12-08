import java.io.*;
import java.util.*;
import java.text.*;

// Main class to control the flow of the Parking System
public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static ParkingLot parkingLot;
    private static EntryStationOperator operator;

    public static void main(String[] args) {
        initializeSystem(); // Initialize parking lot and operator
        showMenu(); // Start menu loop
    }

    // Gather initial inputs from user (total spots, operator info)
    private static void initializeSystem() {
        System.out.println("=== Parking System Initialization ===");
        System.out.print("Enter total number of parking spots (e.g., 30): ");
        int totalSpots = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        System.out.print("Enter operator ID: ");
        String operatorId = scanner.nextLine();

        System.out.print("Enter operator name: ");
        String operatorName = scanner.nextLine();

        parkingLot = new ParkingLot(totalSpots);
        operator = new EntryStationOperator(operatorId, operatorName, parkingLot);
        System.out.println("\nSystem initialized successfully!\n");
    }

    // Display menu and handle user choices
    private static void showMenu() {
        while (true) {
            System.out.println("\n=== Parking System Menu ===");
            System.out.println("1. Enter Parking (Print Ticket)");
            System.out.println("2. Advise Customer with Free Spot");
            System.out.println("3. Assign Parking Spot");
            System.out.println("4. View Operator Information");
            System.out.println("5. Checkout (Pay for Parking)");
            System.out.println("6. Exit");
            System.out.print("\nEnter your choice (1-6): ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    printTicket(); // Generate and print ticket
                    break;
                case 2:
                    adviseCustomer(); // Suggest free spot
                    break;
                case 3:
                    assignParkingSpot(); // Let user pick and assign spot
                    break;
                case 4:
                    viewOperatorInfo(); // Show operator data
                    break;
                case 5:
                    checkout(); // Checkout and payment
                    break;
                case 6:
                    System.out.println("\nThank you for using the Parking System. Goodbye!");
                    return;
                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    // Generate a ticket and store to file
    private static void printTicket() {
        System.out.println("\n=== Print Ticket ===");
        System.out.print("Enter vehicle plate number: ");
        String plateNumber = scanner.nextLine();

        String entryId = UUID.randomUUID().toString().substring(0, 8);
        Ticket ticket = new Ticket(entryId, plateNumber, new Date());
        TicketDatabase.saveTicket(ticket);
        TicketPrinter.print(ticket); // Show to user
    }

    // Show available spot
    private static void adviseCustomer() {
        System.out.println("\n=== Advising Customer ===");
        System.out.println(operator.adviseCustomerWithFreeSpot());
    }

    // Assign user to specific spot of their choice
    private static void assignParkingSpot() {
        System.out.println("\n=== Assign Parking Spot ===");
        System.out.print("Enter vehicle plate number: ");
        String plateNumber = scanner.nextLine();

        System.out.print("Enter desired parking spot ID: ");
        int spotId = scanner.nextInt();
        scanner.nextLine();

        boolean success = operator.assignParkingSpot(plateNumber, spotId);
        if (success) {
            System.out.println("Spot " + spotId + " assigned to vehicle " + plateNumber);
        } else {
            System.out.println("Spot is already occupied or invalid.");
        }
    }

    // Show info about the operator
    private static void viewOperatorInfo() {
        System.out.println("\n=== Operator Information ===");
        System.out.println(operator.getOperatorInfo());
    }

    // Checkout process: compute time, fee, and release spot
    private static void checkout() {
        System.out.println("\n=== Checkout ===");
        System.out.print("Enter vehicle plate number to checkout: ");
        String plateNumber = scanner.nextLine();

        ParkingSpot spot = operator.getAssignedSpotByPlate(plateNumber);
        if (spot != null && spot.isOccupied()) {
            long duration = spot.getParkingDuration();
            double fee = calculateParkingFee(duration);

            System.out.println("Duration: " + duration + " minutes");
            System.out.println("Amount due: $" + fee);
            System.out.print("Pay now? (yes/no): ");
            String pay = scanner.nextLine();
            if (pay.equalsIgnoreCase("yes")) {
                spot.setOccupied(false);
                spot.setVehiclePlateNumber(null);
                spot.setEntryTime(null);
                ParkingHistoryDatabase.saveCheckout(plateNumber, fee);
                System.out.println("Payment received. Thank you!");
            } else {
                System.out.println("Payment cancelled.");
            }
        } else {
            System.out.println("No active spot found for this vehicle.");
        }
    }

    // Fee calculation
    private static double calculateParkingFee(long minutes) {
        return minutes * 0.10;
    }
}

// Ticket class holds data about each entry
class Ticket {
    private String entryId;
    private String plateNumber;
    private Date entryTime;

    public Ticket(String entryId, String plateNumber, Date entryTime) {
        this.entryId = entryId;
        this.plateNumber = plateNumber;
        this.entryTime = entryTime;
    }

    public String getEntryId() { return entryId; }
    public String getPlateNumber() { return plateNumber; }
    public Date getEntryTime() { return entryTime; }
}

// Saves tickets to a local file
class TicketDatabase {
    private static final String FILE = "tickets.txt";

    public static void saveTicket(Ticket ticket) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE, true))) {
            writer.write(ticket.getEntryId() + "," + ticket.getPlateNumber() + "," + ticket.getEntryTime() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// Writes ticket info to console
class TicketPrinter {
    public static void print(Ticket ticket) {
        System.out.println("\n=== Ticket ===");
        System.out.println("ID: " + ticket.getEntryId());
        System.out.println("Plate: " + ticket.getPlateNumber());
        System.out.println("Time: " + ticket.getEntryTime());
        System.out.println("Keep this ticket!\n");
    }
}

// Class to track history of parking payments
class ParkingHistoryDatabase {
    private static final String FILE = "checkout_history.txt";

    public static void saveCheckout(String plateNumber, double fee) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE, true))) {
            writer.write("Plate: " + plateNumber + ", Fee: $" + fee + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// Holds parking spots and their data
class ParkingLot {
    private List<ParkingSpot> spots;

    public ParkingLot(int totalSpots) {
        spots = new ArrayList<>();
        for (int i = 1; i <= totalSpots; i++) {
            spots.add(new ParkingSpot(i));
        }
    }

    public List<ParkingSpot> getAvailableSpots() {
        List<ParkingSpot> available = new ArrayList<>();
        for (ParkingSpot s : spots) {
            if (!s.isOccupied()) available.add(s);
        }
        return available;
    }

    public ParkingSpot getSpot(int id) {
        for (ParkingSpot s : spots) {
            if (s.getSpotId() == id) return s;
        }
        return null;
    }

    public boolean occupySpot(int id, String plate) {
        ParkingSpot s = getSpot(id);
        if (s != null && !s.isOccupied()) {
            s.setOccupied(true);
            s.setVehiclePlateNumber(plate);
            s.setEntryTime(new Date().toString());
            return true;
        }
        return false;
    }

    public List<ParkingSpot> getAllSpots() {
        return spots;
    }
}

// Single parking spot record
class ParkingSpot {
    private int spotId;
    private boolean occupied;
    private String plateNumber;
    private String entryTime;

    public ParkingSpot(int id) {
        this.spotId = id;
        this.occupied = false;
    }

    public int getSpotId() { return spotId; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean val) { occupied = val; }
    public String getVehiclePlateNumber() { return plateNumber; }
    public void setVehiclePlateNumber(String plate) { plateNumber = plate; }
    public String getEntryTime() { return entryTime; }
    public void setEntryTime(String time) { entryTime = time; }

    public long getParkingDuration() {
        if (entryTime == null) return 0;
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
            Date start = fmt.parse(entryTime);
            long diff = new Date().getTime() - start.getTime();
            return diff / (60 * 1000);
        } catch (ParseException e) {
            return 0;
        }
    }
}

// Operator role handling assigning, info, and lookup
class EntryStationOperator {
    private String operatorId;
    private String operatorName;
    private ParkingLot lot;

    public EntryStationOperator(String id, String name, ParkingLot lot) {
        this.operatorId = id;
        this.operatorName = name;
        this.lot = lot;
    }

    public String adviseCustomerWithFreeSpot() {
        List<ParkingSpot> available = lot.getAvailableSpots();
        return available.isEmpty() ? "No spots available." : "Available spot: " + available.get(0).getSpotId();
    }

    public boolean assignParkingSpot(String plate, int spotId) {
        return lot.occupySpot(spotId, plate);
    }

    public String getOperatorInfo() {
        return "ID: " + operatorId + ", Name: " + operatorName;
    }

    public ParkingSpot getAssignedSpotByPlate(String plate) {
        for (ParkingSpot s : lot.getAllSpots()) {
            if (plate.equals(s.getVehiclePlateNumber()) && s.isOccupied()) {
                return s;
            }
        }
        return null;
    }
}
