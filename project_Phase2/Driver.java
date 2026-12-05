/*
 * A driver. The plate and the vehicle type have no setters because
 * both are keys in the drivers' indexes.
 */
public class Driver extends Person implements IDriver {

    private String vehiclePlate;
    private VehicleType vehicleType;

    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
        super(id, name, phoneNumber); // Person checks the name and the phone number
        checkPlate(vehiclePlate);
        if (vehicleType == null)
            throw new IllegalArgumentException("vehicle type can't be null");
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // The plate must be 3 uppercase letters then 4 digits, like ABC1234
    private void checkPlate(String plate) {
        if (plate == null || plate.length() != 7)
            throw new IllegalArgumentException("plate must be 7 characters");
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (c < 'A' || c > 'Z')
                throw new IllegalArgumentException("first 3 must be uppercase letters");
        }
        for (int i = 3; i < 7; i++) {
            char c = plate.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("last 4 must be digits");
        }
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // Drivers are compared by ID
    @Override
    public int compareTo(IDriver other) {
        return Integer.compare(getId(), other.getId());
    }

    public String toString() {
        return "Driver{" + super.toString() + ", plate = " + vehiclePlate + ", type = " + vehicleType + "}";
    }
}
