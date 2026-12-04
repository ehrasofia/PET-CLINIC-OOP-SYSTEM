// we used enum to define the service types and their prices.
// It is used when you have a fixed set of values or choices that should not change.

public enum ServiceType {
    DEWORMING("Deworming", 350.0),
    VACCINATION("Vaccination 4-in-1", 990.0),
    CAT_MALE_KAPON("Kapon - Cat (Male)", 700.0),
    CAT_FEMALE_KAPON("Kapon - Cat (Female)", 800.0),
    DOG_MALE_KAPON("Kapon - Dog (Male)", 800.0),
    DOG_FEMALE_KAPON("Kapon - Dog (Female)", 1000.0),
    LAB_TEST("Lab Test", 1850.0),
    GROOMING("Groom", 500.0);

    private final String label;
    private final double price;

    ServiceType(String label, double price) {
        this.label = label;
        this.price = price;
    }

    public String getLabel() {
        return label;
    }

    public double getPrice() {
        return price;
    }

    // Used by the service drop-down list
    @Override
    public String toString() {
        return label + " (PHP " + String.format("%.2f", price) + ")";
    }
}
