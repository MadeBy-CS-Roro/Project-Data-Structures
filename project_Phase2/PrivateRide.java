
public class PrivateRide extends Ride implements IPrivateRide {

    private IRider rider;

    // constructor to initialize the private ride with pickup and drop-off Date/Time values, driver, and rider
    PrivateRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    // return the rider assigned to this private ride
    public IRider getRider() {
        return rider;
    }

    // set the rider assigned to this private ride
    public void setRider(IRider rider) {
        this.rider = rider;
    }

    // return a formatted string describing the private ride, including the rider
    public String toString() {
        return "PrivateRide{\n\trideID = " + rideID
                + "\n\tpickupLocation = '" + pickupLocation + '\''
                + "\n\tdropoffLocation = '" + dropoffLocation + '\''
                + "\n\ttimeslot= " + timeSlot
                + "\n\tdriver = " + driver
                + "\n\trider = " + rider + '}';
    }

    // check whether a rider participates in this private ride
    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

}
