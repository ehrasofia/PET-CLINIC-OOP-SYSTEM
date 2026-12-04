
/**
 * A clinic visit of one pet for one service.
 * ABSTRACTION: implements the Billable interface.
 * ENCAPSULATION: private attributes with validated setters.
 */
public class Visit implements Billable {
    private int id;
    private Pet pet;
    private ServiceType service;
    private String date;
    private String notes;
    private boolean paid;

    public Visit(int id, Pet pet, ServiceType service, String date, String notes) {
        this.id = id;
        setPet(pet);
        setService(service);
        setDate(date);
        setNotes(notes);
        this.paid = false;
    }

    public int getId() {
        return id;
    }

    public Pet getPet() {
        return pet;
    }

    public ServiceType getService() {
        return service;
    }

    public String getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getStatus() {
        return paid ? "Paid" : "Unpaid";
    }

    public void setPet(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Please select a pet. If no pet is available, please add a pet first.");
        }
        this.pet = pet;
    }

    public void setService(ServiceType service) {
        if (service == null) {
            throw new IllegalArgumentException("Please select a service.");
        }
        this.service = service;
    }

   public void setDate(String date) {
    if (date == null || date.isEmpty()) {
        throw new IllegalArgumentException("Visit date is required.");
    }
    this.date = date;
}

    public void setNotes(String notes) {
        if (notes == null) {
            this.notes = "";
        } else {
            this.notes = notes.trim();
        }
    }

    public void markPaid() {
        this.paid = true;
    }

    // POLYMORPHISM: the bill uses the pet's own checkup fee (Dog, Cat or OtherPet)
    @Override
    public double getBillAmount() {
        return service.getPrice() + pet.getCheckupFee();
    }

    @Override
    public String getBillDescription() {
        return service.getLabel() + " for " + pet.getName() + " (" + pet.getSpecies() + ")";
    }

    public String getFormattedId() {
        return String.format("VISIT-%04d", id);
    }
}
