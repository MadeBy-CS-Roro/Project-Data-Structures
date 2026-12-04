
public abstract class Ride implements IRide {

    protected int rideID;
    protected String pickupLocation;
    protected String dropoffLocation;
    protected ITimeSlot timeSlot;
    protected IDriver driver;

    // constructor to initialize the ride with pickup and drop-off Date/Time values
    public Ride(int id, String PL, String DL, ITimeSlot slot, IDriver D) {
        rideID = id;
        pickupLocation = PL;
        dropoffLocation = DL;
        timeSlot = slot;
        driver = D;
    }

    // return the ride ID
    public int getRideId() {
        return rideID;
    }

    // return the pickup location
    public String getPickupLocation() {
        return pickupLocation;
    }

    // Returns the drop-off location.
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    // Returns the time slot [pickup date/time, drop-off date/time).
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    // return the driver
    public IDriver getDriver() {
        return driver;
    }

    // return a formatted string describing the ride
    @Override
    public String toString() {
        return "Ride{"
                + "rideID= " + rideID
                + ", pickupLocation= '" + pickupLocation + '\''
                + ", dropoffLocation= '" + dropoffLocation + '\''
                + ", timeslot= " + timeSlot
                + ", driver= " + driver
                + '}';
    }

    // Compares rides by ride ID
    @Override
    public int compareTo(IRide other) {
        return rideID - other.getRideId();
    }

    // check whether a rider participates in this ride, didn't implement in Ride
    // class since it is an abstract class and cannot have rider, implemented in
    // PrivateRide and SharedRide classes
    public abstract boolean hasRider(int riderId);

}
