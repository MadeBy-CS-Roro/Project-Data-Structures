public class PrivateRide extends Ride implements IPrivateRide {
    private IRider rider;

    // constructor to initialize the private ride with pickup and drop-off Date/Time values, driver, and rider
    public PrivateRide(String PL, IDateTime PT, String DL, IDateTime DT, IDriver D, int id, IRider R) {
        super(id, PL, PT, DL, DT, D);
        this.rider = R;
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
        return "PrivateRide{\n\trideID = " + rideID +     
        "\n\tpickupLocation = '" + pickupLocation + '\'' + 
        "\n\tdropoffLocation = '" + dropoffLocation + '\'' +
        "\n\ttimeslot= " + timeSlot +
        "\n\tdriver = " + driver +
        "\n\trider = " + rider + '}';
    }
    // check whether a rider participates in this private ride
    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

    public static void main(String[] args){
        Ride test = new PrivateRide("City1", new DateTime(2026, 3, 3, 3, 0), "City2", new DateTime(2026, 3, 4, 3, 0), new Driver(5, "Ali", "0551111111", "ABC1111", VehicleType.SEDAN), 1, new Rider(5, "Ali", "0551111111", "a@x.com", "Riyadh"));
        System.out.println(test);
    }
}