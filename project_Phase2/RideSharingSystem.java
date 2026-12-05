import java.io.*;

public class RideSharingSystem implements IRideSharingSystem {
    private IBST<Integer, IRider> ridersByID;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    private IBST<Integer, IDriver> driversByID;
    private IBST<String, IDriver> driversByVehiclePlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    private IBST<Integer, IRide> ridesByID;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupDateTime;

    private int nextRide; // For generating unique ride IDs

    // Constructor
    public RideSharingSystem() {
        ridersByID = new BST<>();
        ridersByName = new BST<>();
        ridersByHomeCity = new BST<>();
        driversByID = new BST<>();
        driversByVehiclePlate = new BST<>();
        driversByVehicleType = new BST<>();
        ridesByID = new BST<>();
        ridesByPickupLocation = new BST<>();
        ridesByPickupDateTime = new BST<>();
        nextRide = 1;
    }

    // Loads riders from a CSV file.
    // Returns the number of the loaded riders, or -1 if the file cannot be opened.
    public int loadRidersFromCSV(String ridersFilePath) {
        int loadedCount = 0;
        BufferedReader br;
        try { // Open the CSV file for reading
            br = new BufferedReader(new FileReader(ridersFilePath));
        } catch (IOException e) {
            return -1;
        }
        try {
            String nextLine; // Read each line of the CSV file
            while ((nextLine = br.readLine()) != null) { // Split the line into fields using comma as the delimiter
                try {
                    String[] fields = nextLine.split(",");
                    int riderId = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String email = fields[2].trim();
                    String phoneNumber = fields[3].trim();
                    String homeCity = fields[4].trim();
                    Rider rider = new Rider(riderId, name, email, phoneNumber, homeCity);
                    if (addRider(rider)) { // Add the rider to the system and increment the count if successful
                        loadedCount++;
                    } 
                } catch (Exception e) {
                    continue; // Skip this line and continue with the next one if there is an error parsing the fields
                }
            }
            br.close();
            return loadedCount;
        } catch (IOException e) {
            return loadedCount;
        }

    }

    // Loads drivers from a CSV file.
    // Returns the number of drivers loaded if successful; -1 otherwise.
    public int loadDriversFromCSV(String driversFilePath) {
        int loadedCount = 0;
        BufferedReader br;
        try { // Open the CSV file for reading
            br = new BufferedReader(new FileReader(driversFilePath));
        } catch (IOException e) {
            return -1;
        }
        try {
            String nextLine; // Read each line of the CSV file
            while ((nextLine = br.readLine()) != null) { // Split the line into fields using comma as the delimiter
                try {
                    String[] fields = nextLine.split(",");
                    int driverId = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String phoneNumber = fields[2].trim();
                    String vehiclePlate = fields[3].trim();
                    VehicleType vehicleType = VehicleType.valueOf(fields[4].trim().toUpperCase());
                    Driver driver = new Driver(driverId, name, phoneNumber, vehiclePlate, vehicleType);
                    if (addDriver(driver))
                        loadedCount++;
                    
                } catch (Exception e) {
                    continue; // Skip this line and continue with the next one if there is an error parsing the fields
                }
            }
            br.close();
            return loadedCount;
        } catch (IOException e) {
            return loadedCount;
        }
    }

    // Loads rides from a CSV file. All referenced riders and the assigned driver
    // must already exist. It must enforce conflict rules
    // Returns the number of rides loaded if successful; -1 otherwise.
    public int loadRidesFromCSV(String ridesFilePath) {
        int loadedCount = 0;
        BufferedReader br;
        try { // Open the CSV file for reading
            br = new BufferedReader(new FileReader(ridesFilePath));
        } catch (IOException e) {
            return -1;
        }
        try {
            String nextLine; // Read each line of the CSV file
            while ((nextLine = br.readLine()) != null) { // Split the line into fields using comma as the delimiter
                try {
                    String[] fields = nextLine.split(",");
                    String rideType = fields[0].trim();
                    if (!rideType.equalsIgnoreCase("private") && !rideType.equalsIgnoreCase("shared")) {
                        continue; // Skip this line and continue with the next one
                    } else if (rideType.equalsIgnoreCase("private")) { // If the ride type is private, we will create a
                                                                       // PrivateRide object
                        String pickupLocation = fields[1].trim();
                        String pickupDateTimeStr = fields[2].trim();
                        IDateTime pickupDateTime = parsDateTime(pickupDateTimeStr);
                        String dropoffDateTimeStr = fields[3].trim();
                        IDateTime dropoffDateTime = parsDateTime(dropoffDateTimeStr);
                        ITimeSlot timeSlot = new TimeSlot(pickupDateTime, dropoffDateTime);
                        String dropoffLocation = fields[4].trim();
                        int driverId = Integer.parseInt(fields[5].trim());
                        int riderId = Integer.parseInt(fields[6].trim());

                        if (schedulePrivateRide(pickupLocation, dropoffLocation, timeSlot, riderId, driverId) == -1) {
                            continue;
                        } else {
                            loadedCount++; // Increment the count of successfully loaded rides
                        }
                    } else if (rideType.equalsIgnoreCase("shared")) { // If the ride type is shared, we will create a
                                                                      // SharedRide object
                        String pickupLocation = fields[1].trim();
                        String pickupDateTimeStr = fields[2].trim();
                        IDateTime pickupDateTime = parsDateTime(pickupDateTimeStr);
                        String dropoffDateTimeStr = fields[3].trim();
                        IDateTime dropoffDateTime = parsDateTime(dropoffDateTimeStr);
                        ITimeSlot timeSlot = new TimeSlot(pickupDateTime, dropoffDateTime);
                        String dropoffLocation = fields[4].trim();
                        int driverId = Integer.parseInt(fields[5].trim());
                        String[] riderIdsStr = fields[6].trim().split(";");
                        int[] riderIds = new int[riderIdsStr.length];
                        for (int i = 0; i < riderIds.length; i++) {
                            riderIds[i] = Integer.parseInt(riderIdsStr[i].trim());
                        }
                        if (scheduleSharedRide(pickupLocation, dropoffLocation, timeSlot, riderIds, driverId) != -1)
                            loadedCount++;

                    }

                } catch (Exception e) {
                    continue;
                }
            }
            br.close();
        } catch (IOException e) {
            return loadedCount;
        }
        return loadedCount;

    }

    // ------------------------------------------ Rider
    // -------------------------------------------------------
    // Adds a rider to the system. Returns true if added; false if a rider with the
    // same ID already exists.
    public boolean addRider(IRider rider) {
        if (ridersByID.findKey(rider.getId())) {
            return false; // Rider with this ID already exists
        }
        // Insert the rider into the ridersByID BST and add to the nested BSTs
        if (ridersByID.insert(rider.getId(), rider)) {
            addToNested(ridersByName, rider.getName(), rider.getId(), rider);
            addToNested(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
            return true;
        } else
            return false;

    }

    // Searches for a rider by their ID. Returns the rider if found; null otherwise.
    public IRider searchRiderById(int riderId) {
        if (ridersByID.findKey(riderId)) {
            return ridersByID.retrieve();
        } else
            return null;
    }

    // Searches for all riders whose full name exactly matches the given name.
    // Returns a list of matching riders; empty list if none found.
    public LinkedList<IRider> searchRidersByName(String fullName) {
        if (ridersByName.findKey(fullName)) {
            return ridersByName.retrieve().inOrder();
        } else
            return new LinkedList<>();
    }

    // Searches for all riders from the specified home city. Returns a list of
    // matching riders; empty list if none found.
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        if (ridersByHomeCity.findKey(homeCity)) {
            return ridersByHomeCity.retrieve().inOrder();
        } else
            return new LinkedList<>();
    }

    // All riders, sorted by ID.
    public LinkedList<IRider> getAllRiders() {
        return ridersByID.inOrder();
    }

    // Removes a rider and performs cascade deletion of associated rides.
    public boolean removeRider(int riderId) {
        if (!ridersByID.findKey(riderId))
            return false; // Rider not found
        IRider rider = ridersByID.retrieve();

        // Get the ride from the rider schedule
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        for (Node<IRide> current = rides.getHead(); current != null; current = current.getNext()) {
            IRide r = current.getData();
            if (r instanceof PrivateRide)
                cancelRide(r.getRideId()); // Cancel the private ride if the rider is part of it
            else {
                ISharedRide shared = (ISharedRide) r;
                shared.removeParticipantById(riderId); // Remove the rider from the shared ride
                rider.getSchedule().removeKey(r.getTimeSlot()); // Remove the ride from the rider's schedule
                if (shared.isEmpty()) // If the shared ride has no participants left, cancel it
                    cancelRide(r.getRideId());
            }
        }

        // Remove the rider from the system
        removeFromNested(ridersByName, rider.getName(), riderId); // Remove it from the name BST
        removeFromNested(ridersByHomeCity, rider.getHomeCity(), riderId); // Remove it from the HomeCity BST
        ridersByID.removeKey(riderId); // Removing it from the ID BST
        return true;
    }

    // --------------------------------------- Driver
    // --------------------------------------------------

    // Adds a driver to the system after enforcing uniqueness by ID and by vehicle
    // plate number (no two drivers may share the same plate). Returns true if
    // added; false if duplicate ID, duplicate plate, or invalid
    public boolean addDriver(IDriver driver) {
        if (driversByID.findKey(driver.getId()) || driversByVehiclePlate.findKey(driver.getVehiclePlate()))
            return false;
        driversByID.insert(driver.getId(), driver);
        driversByVehiclePlate.insert(driver.getVehiclePlate(), driver);
        addToNested(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    // Searches for a driver by ID.
    public IDriver searchDriverById(int driverId) {
        if (driversByID.findKey(driverId)) {
            return driversByID.retrieve();
        } else
            return null;
    }

    // Searches for all drivers with the specified vehicle type.
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        if (driversByVehicleType.findKey(vehicleType)) {
            return driversByVehicleType.retrieve().inOrder();
        } else
            return new LinkedList<>();
    }

    // All drivers, sorted by ID.
    public LinkedList<IDriver> getAllDrivers() {
        return driversByID.inOrder();
    }

    // Removes a driver and performs cascade deletion of their assigned rides
    public boolean removeDriver(int driverId) {
        if (!driversByID.findKey(driverId))
            return false;// Driver not found
        IDriver driver = driversByID.retrieve();
        // Cancel all rides assigned to this driver
        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        for (Node<IRide> current = rides.getHead(); current != null; current = current.getNext()) {
            IRide r = current.getData();
            cancelRide(r.getRideId());
        }

        // Remove the driver from the system
        removeFromNested(driversByVehicleType, driver.getVehicleType(), driverId);
        driversByVehiclePlate.removeKey(driver.getVehiclePlate());
        driversByID.removeKey(driverId);
        return true;
    }

    // --------------------------------------- Ride
    // ---------------------------------

    // Schedules a private ride for one rider with one driver
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId,
            int driverId) {
        if (!ridersByID.findKey(riderId))
            return -1; // Rider not found
        if (!driversByID.findKey(driverId))
            return -1; // Driver not found

        IRider rider = ridersByID.retrieve();
        IDriver driver = driversByID.retrieve();

        // Check for scheduling conflicts
        if (driver.getSchedule().findKey(timeSlot) || rider.getSchedule().findKey(timeSlot))
            return -1; // There is conflict in the schedules

        // Create and add the private ride
        int rideId = nextRide;
        IRide newRide = new PrivateRide(rideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        // Insert it to the ride indexes
        ridesByID.insert(rideId, newRide);
        addToNested(ridesByPickupLocation, pickupLocation, rideId, newRide);
        addToNested(ridesByPickupDateTime, timeSlot.getStart(), rideId, newRide);

        // Insert the schedules for the rider and the driver
        rider.getSchedule().insert(timeSlot, newRide);
        driver.getSchedule().insert(timeSlot, newRide);

        nextRide++;
        return rideId;
    }

    // Schedules a shared ride for multiple riders with one driver
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds,
            int driverId) {
        if (riderIds == null || riderIds.length < 2)
            return -1;
        if (!driversByID.findKey(driverId))
            return -1; // Driver not found

        IDriver driver = driversByID.retrieve();
        if(driver.getSchedule().findKey(timeSlot))
            return -1; // Driver has a scheduling conflict

        IBST<Integer, IRider> checkedRiders = new BST<>();
        for (int riderId : riderIds) { // Check on each rider if they all exist
            if (!ridersByID.findKey(riderId))
                return -1; // One of the riders does not exist
            IRider rider = ridersByID.retrieve();
            if (rider.getSchedule().findKey(timeSlot))
                return -1;
            if (!checkedRiders.insert(riderId, rider))
                return -1;
        }

        // Create and add the shared ride
        int rideId = nextRide;
        SharedRide newRide = new SharedRide(rideId, pickupLocation, dropoffLocation, timeSlot, driver);

        // Add the riders in the ride participant and add it to the schedule
        for (int riderId : riderIds) {
            checkedRiders.findKey(riderId);
            IRider rider = checkedRiders.retrieve();
            newRide.addParticipant(rider);
            rider.getSchedule().insert(timeSlot, newRide);
        }
        driver.getSchedule().insert(timeSlot, newRide);

        // Insert it to the ride indexes
        ridesByID.insert(rideId, newRide);
        addToNested(ridesByPickupLocation, pickupLocation, rideId, newRide);
        addToNested(ridesByPickupDateTime, timeSlot.getStart(), rideId, newRide);

        nextRide++;
        return rideId;
    }

    public boolean cancelRide(int rideId) {
        if (!ridesByID.findKey(rideId))
            return false; // Ride does not exist

        IRide ride = ridesByID.retrieve();

        // Remove the ride from the driver and rider(s) schedule
        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

        // If the ride is a private ride, remove it from the rider's schedule; if it's a shared ride, remove it from all participants' schedules
        if (ride instanceof PrivateRide) {
            ((PrivateRide) ride).getRider().getSchedule().removeKey(ride.getTimeSlot());
        }
        // If the ride is a shared ride, remove it from all participants' schedules
        else { // SharedRide
            LinkedList<IRider> riders = ((SharedRide) ride).getParticipants();
            for (Node<IRider> current = riders.getHead(); current != null; current = current.getNext()) {
                current.getData().getSchedule().removeKey(ride.getTimeSlot());
            }
        }

        // Remove the ride from the unique ride-id index
        ridesByID.removeKey(ride.getRideId());
        // Remove the ride from the two nested indexes
        removeFromNested(ridesByPickupLocation, ride.getPickupLocation(), rideId);
        removeFromNested(ridesByPickupDateTime, ride.getTimeSlot().getStart(), rideId);
        return true;
    }

    // Searches for all rides whose pickup location matches the given location (may
    // return multiple if pickup locations repeat).
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        if (pickupLocation == null || pickupLocation.isEmpty()) {
            return new LinkedList<>(); // empty list if the location is null or empty
        }
        if (ridesByPickupLocation.findKey(pickupLocation))
            return ridesByPickupLocation.retrieve().inOrder();

        else
            return new LinkedList<>(); // empty list if the location isn't found
    }

    // Searches for all rides that involve a rider with the given name
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        // If the rider name is null or empty, return an empty list
        if (riderName == null || riderName.isEmpty()) {
            return new LinkedList<>();
        }
        // Create a new BST to store the found rides
        IBST<Integer, IRide> found = new BST<>();
        if (ridersByName.findKey(riderName)) {
            // If the rider name is found, retrieve the list of riders with that name and iterate through their schedules to find all rides associated with them
            LinkedList<IRider> riders = ridersByName.retrieve().inOrder();
            for (Node<IRider> p = riders.getHead(); p != null; p = p.getNext()) {
                LinkedList<IRide> rides = p.getData().getSchedule().inOrder();
                for (Node<IRide> r = rides.getHead(); r != null; r = r.getNext())
                    found.insert(r.getData().getRideId(), r.getData());
            }
        }
        return found.inOrder();
    }

    // Participants of the shared ride with this ID, sorted by rider ID.
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (!ridesByID.findKey(rideId)) {
            return new LinkedList<>(); // Return an empty list if the ride ID is not found
        }

        IRide ride = ridesByID.retrieve();
        if (!(ride instanceof ISharedRide)) {
            return new LinkedList<>(); // Return an empty list if the ride is not a shared ride
        }

        return ((ISharedRide) ride).getParticipants(); // Return the participants sorted by rider ID
    }

    // Returns all rides (private and shared) alphabetically ordered by pickup
    // location
    public LinkedList<IRide> getAllRidesAlphabetically() {
        LinkedList<IRide> result = new LinkedList<>();
        LinkedList<IBST<Integer, IRide>> group = ridesByPickupLocation.inOrder();
        for (Node<IBST<Integer, IRide>> g = group.getHead(); g != null; g = g.getNext()) {
            LinkedList<IRide> rides = g.getData().inOrder();
            for (Node<IRide> r = rides.getHead(); r != null; r = r.getNext()) {
                result.addLast(r.getData());
            }
        }
        return result;
    }

    // Rides with from <= pickup date/time <= to, sorted by pickup date/time, then
    // ride ID.
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        LinkedList<IRide> result = new LinkedList<>();
        LinkedList<IBST<Integer, IRide>> group = ridesByPickupDateTime.rangeSearch(from, to);
        for (Node<IBST<Integer, IRide>> g = group.getHead(); g != null; g = g.getNext()) {
            LinkedList<IRide> rides = g.getData().inOrder();
            for (Node<IRide> r = rides.getHead(); r != null; r = r.getNext()) {
                result.addLast(r.getData());
            }
        }
        return result;
    }

    // Drivers of the vehicle type with no ride overlapping the time slot, sorted by
    // ID.
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<>();

        // Check if there are drivers of the specified vehicle type
        if (driversByVehicleType.findKey(vehicleType)) {
            // Retrieve the list of drivers of the specified vehicle type and check their schedules for availability
            LinkedList<IDriver> drivers = driversByVehicleType.retrieve().inOrder();
            // Check each driver to see if they have a scheduling conflict with the specified time slot
            for (Node<IDriver> current = drivers.getHead(); current != null; current = current.getNext()) {
                if (!current.getData().getSchedule().findKey(timeSlot)) {
                    result.addLast(current.getData());
                }
            }
        }
        return result;

    }

    // -----------------------------------Tree Statistics
    // -------------------------------------------------
    // Number of nodes visited when the rider-ID index is searched for this ID
    // (IBST.nbKeyComp).
    public int nbKeyCompRiderById(int riderId) {
        return ridersByID.nbKeyComp(riderId);
    }

    // size() of the given index; for a BST inside a BST, the number of keys of the
    // outer BST.
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersByID.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.size();
            case DRIVERS_BY_ID:
                return driversByID.size();
            case DRIVERS_BY_PLATE:
                return driversByVehiclePlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.size();
            case RIDES_BY_ID:
                return ridesByID.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupDateTime.size();
            default:
                throw new IllegalArgumentException("Invalid index name: " + index);
        }
    }

    // height() of the given index; for a BST inside a BST, the height of the outer
    // BST.
    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersByID.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.height();
            case DRIVERS_BY_ID:
                return driversByID.height();
            case DRIVERS_BY_PLATE:
                return driversByVehiclePlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.height();
            case RIDES_BY_ID:
                return ridesByID.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupDateTime.height();
            default:
                throw new IllegalArgumentException("Invalid index name: " + index);
        }
    }

    // Helping methods for the indexes
    // To add to the nested BST
    private <K extends Comparable<K>, T> void addToNested(IBST<K, IBST<Integer, T>> outer, K key, int id, T obj) {
        // If the outer BST already has the key, retrieve the inner BST and insert the object into it; otherwise, create a new inner BST and insert the object into it, then insert the new inner BST into the outer BST
        if (outer.findKey(key)) {
            outer.retrieve().insert(id, obj);
        } 
        // If the outer BST does not have the key, create a new inner BST, insert the object into it, and then insert the new inner BST into the outer BST
        else {
            IBST<Integer, T> inner = new BST<>();
            inner.insert(id, obj);
            outer.insert(key, inner);
        }
    }

    // To remove from the nested BST
    private <K extends Comparable<K>, T> void removeFromNested(IBST<K, IBST<Integer, T>> outer, K key, int id) {
        // If the outer BST does not have the key, return; otherwise, retrieve the inner BST and remove the object from it. If the inner BST becomes empty after removal, remove the key from the outer BST as well
        if (!outer.findKey(key))
            return;
        // If the outer BST has the key, retrieve the inner BST and remove the object from it. If the inner BST becomes empty after removal, remove the key from the outer BST as well
        IBST<Integer, T> inner = outer.retrieve();
        inner.removeKey(id);
        if (inner.empty())
            outer.removeKey(key);
    }

    // Helping method for loading the date and time
    private IDateTime parsDateTime(String s) {
        String[] dateTime = s.trim().split(" ");
        String[] d = dateTime[0].split("/");
        String[] t = dateTime[1].split(":");
        return new DateTime(Integer.parseInt(d[2]), Integer.parseInt(d[0]), Integer.parseInt(d[1]),
                Integer.parseInt(t[0]), Integer.parseInt(t[1]));
    }
}
