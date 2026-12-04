import java.util.ArrayList;

// The GUI panels only talk to this class.
 
public class Clinic {
    private ArrayList<Owner> owners = new ArrayList<>();
    private ArrayList<Pet> pets = new ArrayList<>();
    private ArrayList<Visit> visits = new ArrayList<>();

    private int nextOwnerId = 1;
    private int nextPetId = 1;
    private int nextVisitId = 1;

    public Clinic() {
        loadSampleData();
    }

    //  Owners 
 public Owner addOwner(String name, String phone, String address) {
    String id = String.format("OWN-%04d", nextOwnerId);
    Owner owner = new Owner(id, name, phone, address);
    owners.add(owner);
    nextOwnerId++;
    return owner;
}

    public void updateOwner(Owner owner, String name, String phone, String address) {
        String oldName = owner.getName();
        String oldPhone = owner.getPhone();
        String oldAddress = owner.getAddress();
        try {
            owner.setName(name);
            owner.setPhone(phone);
            owner.setAddress(address);
        } catch (IllegalArgumentException ex) {
            // put the old values back so the record is never half-updated
            owner.setName(oldName);
            owner.setPhone(oldPhone);
            owner.setAddress(oldAddress);
            throw ex;
        }
    }

    public ArrayList<Owner> getOwners() {
        return new ArrayList<>(owners);
    }

    public ArrayList<Owner> searchOwners(String keyword) {
    ArrayList<Owner> result = new ArrayList<>();
    String key = keyword.trim().toLowerCase();

    for (Owner owner : owners) {
        String id = String.valueOf(owner.getId());
        String name = owner.getName().toLowerCase();
        String phone = owner.getPhone();
        String address = owner.getAddress().toLowerCase();

        if (id.contains(key) || name.contains(key) || phone.contains(key) || address.contains(key)) {
            result.add(owner);
        }
    }

    return result;
}

    //Pets 

    // The new pet is stored as a Pet (parent type), but it is really a Dog, Cat or OtherPet.
    public Pet addPet(String species, String name, int age, String breed, Owner owner) {
        Pet pet;
        if ("Dog".equals(species)) {
            pet = new Dog(nextPetId, name, age, breed, owner);

        } else if ("Cat".equals(species)) {
            pet = new Cat(nextPetId, name, age, breed, owner);

        } else {
            pet = new OtherPet(nextPetId, name, age, breed, owner);
        }

        pets.add(pet);
        nextPetId++;
        return pet;
    }

    public void updatePet(Pet pet, String name, int age, String breed, Owner owner) {
        String oldName = pet.getName();
        int oldAge = pet.getAge();
        String oldBreed = pet.getBreed();
        Owner oldOwner = pet.getOwner();

        try {
            pet.setName(name);
            pet.setAge(age);
            pet.setBreed(breed);
            pet.setOwner(owner);
        } catch (IllegalArgumentException ex) {
            pet.setName(oldName);
            pet.setAge(oldAge);
            pet.setBreed(oldBreed);
            pet.setOwner(oldOwner);
            throw ex;
        }
    }

    public ArrayList<Pet> getPets() {
        return new ArrayList<>(pets);
    }

  public ArrayList<Pet> searchPets(String keyword) {
    ArrayList<Pet> result = new ArrayList<>();
    String key = keyword.trim().toLowerCase();

    for (Pet pet : pets) {
        String name = pet.getName().toLowerCase();
        String species = pet.getSpecies().toLowerCase();
        String breed = pet.getBreed().toLowerCase();
        String owner = pet.getOwner().getName().toLowerCase();

        if (name.contains(key) || species.contains(key)
                || breed.contains(key) || owner.contains(key)) {
            result.add(pet);
        }
    }

    return result;
}

    //Visits and billing

    public Visit addVisit(Pet pet, ServiceType service, String date, String notes) {
        Visit visit = new Visit(nextVisitId, pet, service, date, notes);
        visits.add(visit);
        nextVisitId++;
        return visit;
    }

    public ArrayList<Visit> getVisits() {
        return new ArrayList<>(visits);
    }

  public ArrayList<Visit> searchVisits(String keyword) {
    ArrayList<Visit> result = new ArrayList<>();
    String key = keyword.trim().toLowerCase();

    for (Visit visit : visits) {
        String petName = visit.getPet().getName().toLowerCase();
        String ownerName = visit.getPet().getOwner().getName().toLowerCase();
        String service = visit.getService().getLabel().toLowerCase();
        String date = visit.getDate().toString();

        if (petName.contains(key) || ownerName.contains(key)
                || service.contains(key) || date.contains(key)) {
            result.add(visit);
        }
    }
    return result;
}

    // POLYMORPHISM: each visit is used through the Billable interface
    public double getTotalUnpaid() {
        double total = 0;
        for (Visit v : visits) {
            Billable bill = v;
            if (!v.isPaid()) {
                total += bill.getBillAmount();
            }
        }
        return total;
    }

    //Sample data so the program is not empty when it starts 

    private void loadSampleData() {
        Owner ehra = addOwner("Ehra Sofia Bote", "09617586338", "Trece Martires, Cavite");
        Owner brian = addOwner("Brian Trimotcha", "09608674765", "Trece Martires, Cavite");
        Owner loraine = addOwner("Loraine Cantero", "09452309702", "General Trias, Cavite");
        Owner jade = addOwner("Jade Bilugan", "09936087715", "Imus, Cavite");

        Pet input = addPet("Dog", "Bruno", 48, "Aspin", ehra);
        addPet("Cat", "Gray", 60, "Puspin", brian);
        addPet("Other", "Krong-Krong", 12, "Duck", ehra);
        addPet("Other", "Tai Lung", 16, "Leopard", loraine);
        addPet("Other", "Tachsa", 20, "Cow", loraine);
        addPet("Other", "Snow", 12, "Snow Bear", jade);

        addVisit(input, ServiceType.VACCINATION, "2026-11-26", "Annual vaccine");   
        addVisit(input, ServiceType.LAB_TEST, "2026-07-01", "Blood Test");    
        addVisit(input, ServiceType.DEWORMING, "2026-08-13", "Monthly Deworming");  
    
    
    }
}
 