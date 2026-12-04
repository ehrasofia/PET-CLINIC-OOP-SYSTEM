/**
 * ENCAPSULATION: all attributes are private.
 * They are read with getters and changed with validated setters.
 */
public class Owner {
    private String id;
    private String name;
    private String phone;
    private String address;

    public Owner(String id, String name, String phone, String address) {
        this.id = id;
        setName(name);
        setPhone(phone);
        setAddress(address);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name is required.");
        }
        this.name = name.trim();
    }

        //phone number validation
    public void setPhone(String phone) {
    if (phone == null || phone.isEmpty()) {
        throw new IllegalArgumentException("Phone number is required.");
    }

    if (phone.length() != 11) {
        throw new IllegalArgumentException("Phone number must contain exactly 11 digits.");
    }

    this.phone = phone;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required.");
        }
        this.address = address.trim();
    }

    // Used in pets management yung dropdown list of owners
    @Override
    public String toString() {
        return id + " - " + name;
    }
}
