import java.util.InputMismatchException;
import java.util.Scanner;
public class Main{
    public static void main(String[] args) {
        RideSharingSystem rideSharingSystem = new RideSharingSystem();
        int loadingNo = 0; // Variable to store the number of records loaded from CSV files
        loadingNo = rideSharingSystem.loadRidersFromCSV("riders_100.csv"); // Load Riders CSV
        if(loadingNo != -1) 
            System.out.println("Riders file loading successful. The number of riders Loaded is: " + loadingNo);
        else
            System.out.println("Riders file loading failed");
        loadingNo = rideSharingSystem.loadDriversFromCSV("drivers_30.csv"); // Load Drivers CSV
        if(loadingNo != -1) 
            System.out.println("Drivers file loading successful. The number of drivers Loaded is: " + loadingNo);
        else
            System.out.println("Drivers file loading failed");
        loadingNo = rideSharingSystem.loadRidesFromCSV("rides_40.csv"); // Load Rides CSV
        if(loadingNo != -1) 
            System.out.println("Rides file loading successful. The number of rides Loaded is: " + loadingNo);
        else
            System.out.println("Rides file loading failed");
        Scanner scanner = new Scanner(System.in);
        LinkedList result; // To store LinkedList result
        IRider tempRider; // To store Rider when needed
        int User_input = -1; // Initialize User_input to a value that is not 0 since it will be used to control the loop
        System.out.println("Welcome to the Ride Sharing System!");
        while (User_input != 0) {
            System.out.println("Please select an option:");
            System.out.println("1. List all riders.");
            System.out.println("2. Search for a rider by ID, and show the number of key comparisons the search made.");
            System.out.println("3. Search for riders by home city.");
            System.out.println("4. List all rides alphabetically by pickup location.");
            System.out.println("5. Show the schedule of a rider or a driver.");
            System.out.println("6. Show the size, the height, and the smallest possible height of each of the nine indexes.");
            System.out.println("7. Add a rider.");
            System.out.println("8. List the rides whose pickup time falls in a given range.");
            System.out.println("9. Find the available drivers of a given vehicle type for a given time slot.");
            System.out.println("10. Add a ride.");
            System.out.println("11. Cancel a ride.");
            System.out.println("12. Remove a rider.");
            System.out.println("0. Exit the program.");

            try{ // Validate the user input
                User_input = scanner.nextInt();
            
            
                scanner.nextLine(); // garbage collection

                result = new LinkedList<>(); // Refresh the LinkedList result
                tempRider = null;

                switch(User_input){
                    case 1: // List all riders
                        result = rideSharingSystem.getAllRiders(); // Saving the result to check if it gives result or not
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;
                    case 2: // Search for rider by ID
                        System.out.println("Enter rider ID: ");
                        int riderId = scanner.nextInt();
                        tempRider = rideSharingSystem.searchRiderById(riderId);
                        System.out.println("Key comparisons: " + rideSharingSystem.nbKeyCompRiderById(riderId));
                        if(tempRider == null){ // Check if there is a rider with this ID
                            System.out.println("Rider not found");
                            break;
                        }
                        System.out.println(tempRider);
                        break;

                    case 3: // Search for riders by homecity
                        System.out.println("Enter the home city to search for riders:");
                        String homeCity = scanner.nextLine();
                        if (homeCity.equals(" ") || homeCity.equals("")){
                            System.out.println("You have to enter the home city");
                            break;
                            }
                        result = rideSharingSystem.searchRidersByHomeCity(homeCity); // Saving the result to check if it gives result or not
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;
                    case 4: // List all rides alphabetically by pickup location
                        result = rideSharingSystem.getAllRidesAlphabetically(); // Saving the result to check if it gives result or not
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;
                    case 5: //  Show the schedule of a rider or a driver
                        System.out.println("Which person do you want to see its schedule? Rider or Driver?");
                        String person = scanner.next();
                        System.out.println("Enter the ID: ");
                        int id = scanner.nextInt();
                        if(person.equalsIgnoreCase("rider")){
                            tempRider = rideSharingSystem.searchRiderById(id);
                            if(tempRider == null){
                                System.out.println("Rider not found");
                                break;
                            }
                            result = tempRider.getSchedule().inOrder();
                        }
                        else if(person.equalsIgnoreCase("driver")){
                            IDriver driver = rideSharingSystem.searchDriverById(id);
                            if(driver == null){
                                System.out.println("Driver not found");
                                break;
                            }
                            result = driver.getSchedule().inOrder();
                        }
                        else{
                            System.out.println("Wrong value. You have to enter rider/driver");
                            break;
                        }
                        
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;
                    case 6: // Show the size, the height, and the smallest possible height
                        System.out.println("==========Rider==========");
                        System.out.println("-------Rider By ID-------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDERS_BY_ID) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDERS_BY_ID) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDERS_BY_ID)));
                        System.out.println("------Rider By Name------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDERS_BY_NAME) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDERS_BY_NAME) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDERS_BY_NAME)));
                        System.out.println("----Rider By HomeCity----");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDERS_BY_HOME_CITY) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDERS_BY_HOME_CITY) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDERS_BY_HOME_CITY)));
                        
                        System.out.println("============Driver============");
                        System.out.println("---------Driver By ID---------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.DRIVERS_BY_ID) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.DRIVERS_BY_ID) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.DRIVERS_BY_ID)));
                        System.out.println("-------Driver By Plate-------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.DRIVERS_BY_PLATE) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.DRIVERS_BY_PLATE) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.DRIVERS_BY_PLATE)));
                        System.out.println("----Driver By VehicleType----");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.DRIVERS_BY_VEHICLE_TYPE) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.DRIVERS_BY_VEHICLE_TYPE) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.DRIVERS_BY_VEHICLE_TYPE)));
                        
                        System.out.println("===============Ride===============");
                        System.out.println("------------Ride By ID------------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDES_BY_ID) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDES_BY_ID) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDES_BY_ID)));
                        System.out.println("------Ride By Pickup Location------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDES_BY_PICKUP_LOCATION) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDES_BY_PICKUP_LOCATION) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDES_BY_PICKUP_LOCATION)));
                        System.out.println("-------Ride By Pickup Time-------");
                        System.out.println("Size: " + rideSharingSystem.indexSize(IndexName.RIDES_BY_PICKUP_TIME) + "\nHeight: " + rideSharingSystem.indexHeight(IndexName.RIDES_BY_PICKUP_TIME) + "\n Smallest height possible: " + minHeight(rideSharingSystem.indexSize(IndexName.RIDES_BY_PICKUP_TIME)));
                        break;

                    case 7: // Add a rider
                        try{ // Incase the user's input throws an exception
                            System.out.println("Enter the rider's ID:");
                            int newRiderId = scanner.nextInt();
                            scanner.nextLine(); // garbage collection
                            System.out.println("Enter the rider's name:");
                            String newRiderName = scanner.nextLine();
                            System.out.println("Enter the rider's phone number:");
                            String riderPhoneNumber = scanner.nextLine();
                            System.out.println("Enter the rider's email:");
                            String riderEmail = scanner.nextLine();
                            System.out.println("Enter the rider's HomeCity:");
                            String riderHomeCity = scanner.nextLine();
                            IRider newRider = new Rider(newRiderId, newRiderName, riderEmail, riderPhoneNumber, riderHomeCity);
                            if(rideSharingSystem.addRider(newRider)){
                                System.out.println("Rider added successfully!");
                            } else {
                                System.out.println("Failed to add rider.");
                            }
                            }
                        catch(InputMismatchException e){
                            System.out.println("Wrong input! Try again."); // Message incase the user's made an exception with their input
                            scanner.nextLine(); // garbage collection
                            continue;
                        }

                        catch(Exception e){
                            System.out.println("Something went wrong.." + e.getMessage() + ". Try again later.."); // Message incase any exception
                            continue;
                        }
                        break;

                    case 8: // List the rides whose pickup time falls in a given range.
                        System.out.println("Enter the start time (MM/DD/YYYY HH:MM):");
                        String startTime = scanner.nextLine();
                        IDateTime startDateTime = parse(startTime);
                        System.out.println("Enter the end time (MM/DD/YYYY HH:MM):");
                        String endTime = scanner.nextLine();
                        IDateTime endDateTime = parse(endTime);
                        result = rideSharingSystem.searchRidesByPickupTimeRange(startDateTime, endDateTime);
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;

                    case 9: // Find the available drivers of a given vehicle type for a given time slot.
                        System.out.println("Enter vehicle type: ");
                        String vehicleTypestr = scanner.nextLine();
                        VehicleType vehicleType;
                        try{
                        vehicleType = VehicleType.valueOf(vehicleTypestr.toUpperCase());}
                        catch(IllegalArgumentException e){
                            System.out.println("Invalid vehicle type. Please enter SEDAN, LUXURY_SEDAN, SUV or VAN.");
                            break;
                        }
                        System.out.println("Enter the timeSlot. Start time (MM/DD/YYYY HH:MM):");
                        String startstr = scanner.nextLine();
                        System.out.println("Enter End time (MM/DD/YYYY HH:MM):");
                        String endstr = scanner.nextLine();
                        IDateTime startDate;
                        IDateTime endDate;
                        TimeSlot time;
                        try{
                            startDate = parse(startstr);
                            endDate = parse(endstr);
                            time = new TimeSlot(startDate, endDate);
                        }
                        catch(Exception e){
                            System.out.println("Invalid DateTime format. Please enter the value as MM/DD/YYYY HH:MM");
                            break;
                        }

                        result = rideSharingSystem.findAvailableDrivers(time, vehicleType);
                        if(result.size() == 0)
                            System.out.println("No result");
                        else
                            System.out.println(result);
                        break;
                    case 10: // Add a ride
                        System.out.println("Enter what type of ride (Private/Shared):");
                        try{ // Incase user's input throws an exception
                            String rideType = scanner.nextLine().toLowerCase();
                            System.out.println("Enter the pickup location:");
                            String newPickupLocation = scanner.nextLine();
                            System.out.println("Enter the pickup time (MM/DD/YYYY HH:MM):");
                            String newPickupTime = scanner.nextLine();
                            IDateTime pickupDateTime = parse(newPickupTime);
                            System.out.println("Enter the dropoff time (MM/DD/YYYY HH:MM):");
                            String newDropoffTime = scanner.nextLine();
                            IDateTime dropoffDateTime = parse(newDropoffTime);
                            System.out.println("Enter the dropoff location:");
                            String newDropoffLocation = scanner.nextLine();
                            TimeSlot timeSlot = new TimeSlot(pickupDateTime, dropoffDateTime);
                            if(rideType.equals("private")){ // Enter the rider for privateRide
                                System.out.println("Enter the rider's ID:");
                                int newPrivateRiderId = scanner.nextInt();
                                scanner.nextLine(); // garbage collection
                                System.out.println("Enter the driver's ID:");
                                int newPrivateDriverId = scanner.nextInt();
                                int newId = rideSharingSystem.schedulePrivateRide(newPickupLocation, newDropoffLocation, timeSlot, newPrivateRiderId, newPrivateDriverId);
                                if(newId != -1){
                                    System.out.println("Private ride scheduled successfully! Ride ID: " + newId);
                                } else {
                                    System.out.println("Failed to schedule private ride.");}
                            } else if(rideType.equals("shared")){ // Enter the rider(s) for sharedRide
                                System.out.println("Enter the number of riders:");
                                int numRiders = scanner.nextInt();
                                int[] newSharedRiderIds = new int[numRiders];
                                for(int i = 0; i < numRiders; i++){ 
                                    System.out.println("Enter the ID of rider " + (i + 1) + ":");
                                    newSharedRiderIds[i] = scanner.nextInt();
                                }
                                scanner.nextLine(); // garbage collection
                                System.out.println("Enter the driver's ID:");
                                int newSharedDriverId = scanner.nextInt();
                                int newId = rideSharingSystem.scheduleSharedRide(newPickupLocation, newDropoffLocation, timeSlot, newSharedRiderIds, newSharedDriverId);
                                if(newId != -1){
                                    System.out.println("Shared ride scheduled successfully! Ride ID: " + newId);
                                } else {
                                    System.out.println("Failed to schedule shared ride.");
                                }
                            } else {
                                System.out.println("Invalid ride type. Please enter 'private' or 'shared'.");
                        }}
                        catch(Exception e){
                            System.out.println("Invalid input. Please try again.");
                        }
                        break;
                        
                    case 11: // Cancel a ride
                        System.out.println("Enter the ride ID:");
                        int cancelID = scanner.nextInt();
                        if(rideSharingSystem.cancelRide(cancelID))
                            System.out.println("Canceled successfully!");
                        else
                            System.out.println("Failed to cancel.");
                        break;
                    case 12: // Remove a rider
                        System.out.println("Enter Rider ID: ");
                        int riderID = scanner.nextInt();
                        if(rideSharingSystem.removeRider(riderID))
                            System.out.println("Removed successfully!");
                        else
                            System.out.println("Failed to remove");
                        break;
                    case 0: // End program
                        System.out.println("Exiting the program. Goodbye!");
                        break;
                    default: // If user put wrong integer
                        System.out.println("Invalid option. Please try again.");
                    }
                }

            catch(InputMismatchException e){
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // garbage collection
            }
            catch(Exception e){
                System.out.println("Invalid input. Please Try again");
            }
            
        }

    }

    // Method to count the smallest height possible for n node(s)
    public static int minHeight(int n){
        return (int) Math.ceil(Math.log(n + 1) / Math.log(2) - 1e-9);
    }
    // Method to parse a string into an IDateTime object
    public static IDateTime parse(String s) {
        String[] dateTime = s.trim().split(" ");
        String[] d = dateTime[0].split("/");
        String[] t = dateTime[1].split(":");
        return new DateTime(Integer.parseInt(d[2]), Integer.parseInt(d[0]), Integer.parseInt(d[1]),
                Integer.parseInt(t[0]), Integer.parseInt(t[1]));
    }
}