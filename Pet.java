
public abstract class Pet {
    private int id;
    private String name;
    private int age;
    private String breed;   // breed for Dog/Cat, animal type for OtherPet
    private Owner owner;

    public Pet(int id, String name, int age, String breed, Owner owner) {
        this.id = id;
        setName(name);
        setAge(age);
        setBreed(breed);
        setOwner(owner);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() {
        return breed;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Pet name is required.");
        }
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 ) {
            throw new IllegalArgumentException("Age (months old) cannot be negative.");
        }
        this.age = age;
    }

    public void setBreed(String breed) {
        if (breed == null || breed.trim().isEmpty()) {
            throw new IllegalArgumentException("Breed / Type is required.");
        }
        this.breed = breed.trim();
    }

    public void setOwner(Owner owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Please select an owner. If no owner is available, please add an owner first.");
        }
        this.owner = owner;
    }

    // Each child class must provide its own version of these methods
    // Pet/this class defines what every pet must have, while Dog, Cat, and OtherPet define what those methods actually do.
    public abstract String getSpecies();
    public abstract double getCheckupFee();

    // Used by the pet drop-down list in the Visits screen
    @Override
    public String toString() {
        return id + " - " + name + " (" + getSpecies() + ")";
    }

    public String getFormattedAge() {
        int years = age / 12;
        int months = age % 12;

        if (years == 0) {
            return months + (months == 1 ? " month" : " months");
        }

        if (months == 0) {
            return years + (years == 1 ? " year" : " years");
        }

        return years + (years == 1 ? " year, " : " years, ")
                + months + (months == 1 ? " month" : " months");
    }
}
