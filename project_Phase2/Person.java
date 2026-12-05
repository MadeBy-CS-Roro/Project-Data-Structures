/*
 * The common part of riders and drivers: id, name, phone number and schedule.
 * The name has no setter because it is used as a key in the name index.
 */
public abstract class Person implements IPerson {

    private int id;
    private String name;
    private String phoneNumber;
    private IBST<ITimeSlot, IRide> schedule; // the person's rides, ordered by time slot

    public Person(int id, String name, String phoneNumber) {
        if (name == null)
            throw new IllegalArgumentException("name can't be null");
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber); // checks that the phone number is valid
        this.schedule = new BST<>(); // every person starts with an empty schedule
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // The phone number must be exactly 10 digits
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 10)
            throw new IllegalArgumentException("phone must be 10 digits");
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i)))
                throw new IllegalArgumentException("phone must contain digits only");
        }
        this.phoneNumber = phoneNumber;
    }

    // Returns the schedule BST (key = time slot, data = ride)
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    public String toString() {
        return "id = " + id + ", name = " + name + ", phone = " + phoneNumber;
    }
}
