/*
 * A rider. Email and home city have no setters because the home city
 * is a key in the home-city index.
 */
public class Rider extends Person implements IRider {

    private String email;
    private String homeCity;

    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber); // Person checks the name and the phone number
        if (homeCity == null)
            throw new IllegalArgumentException("home city can't be null");
        this.email = email;
        this.homeCity = homeCity;
    }

    public String getEmail() {
        return email;
    }

    public String getHomeCity() {
        return homeCity;
    }

    // Riders are compared by ID
    @Override
    public int compareTo(IRider other) {
        return Integer.compare(getId(), other.getId());
    }

    public String toString() {
        return "Rider{" + super.toString() + ", email = " + email + ", homeCity = " + homeCity + "}";
    }
}
