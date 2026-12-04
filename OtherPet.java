
public class OtherPet extends Pet {

    public OtherPet(int id, String name, int age, String breed, Owner owner) {
        super(id, name, age, breed, owner);
    }

    @Override
    public String getSpecies() {
        return "Other";
    }

    @Override
    public double getCheckupFee() {
        return 400.0;
    }
}
