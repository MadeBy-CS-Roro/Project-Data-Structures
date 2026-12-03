public class SharedRide extends Ride implements ISharedRide {
     
    private IBST<Integer, IRider> Riders;

    // constructor to initialize the shared ride with pickup and drop-off Date/Time values, driver, and list of riders
    public SharedRide(String PL, IDateTime PT, String DL, IDateTime DT, IDriver D, int rideID){
        super(rideID, PL, PT, DL, DT, D);
        Riders = new BST<Integer,IRider>();
    }

    // Returns the list of riders participating in this shared ride.
    public LinkedList<IRider> getParticipants(){
        return Riders.inOrder();
    }

    // Adds a rider to the shared ride.
    public boolean addParticipant(IRider rider){
        return Riders.insert(rider.getId(), rider);
    }

    // Checks whether a rider with the given ID is participating in this shared ride.
    public boolean hasRider(int riderId){
        return Riders.findKey(riderId);
    }

    // Removes a rider with the given ID from the shared ride.
    public boolean removeParticipantById(int riderId){
        return Riders.removeKey(riderId);
    }

    // Checks whether the shared ride has no riders.
    public boolean isEmpty(){
        return Riders.size() == 0;
    }

	// Returns a formatted string describing the ride.
	public String toString(){
        return "SharedRide{" +
                "\n\trideID= " + rideID +
                "\n\tpickupLocation= '" + pickupLocation + '\'' +
                "\n\tdropoffLocation= '" + dropoffLocation + '\'' +
                "\n\ttimeslot= " + timeSlot +
                "\n\tdriver= " + driver +
                "\n\triders=\n" + getParticipants() + '}';
    }

    public static void main(String[] args){
        SharedRide test = new SharedRide("City1", new DateTime(2026, 3, 3, 3, 0), "City2", new DateTime(2026, 3, 4, 3, 0), new Driver(5, "Ali", "0551111111", "ABC1111", VehicleType.SEDAN), 1);
        test.addParticipant(new Rider(5, "Ali", "0551111111", "a@x.com", "Riyadh"));
        test.addParticipant(new Rider(6, "Ali", "0551111111", "a@x.com", "Riyadh"));
        test.addParticipant(new Rider(4, "Ali", "0551111111", "a@x.com", "Riyadh"));

        System.out.println(test);
    }
}
