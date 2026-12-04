public class SharedRide extends Ride implements ISharedRide {
     
    private IBST<Integer, IRider> Riders;

    // constructor to initialize the shared ride with pickup and drop-off Date/Time values, driver, and list of riders
    SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver){
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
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

}
