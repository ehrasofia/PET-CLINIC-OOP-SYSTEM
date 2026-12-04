
public class Dog extends Pet {

    public Dog(int id, String name, int age, String breed, Owner owner) {
        super(id, name, age, breed, owner);
    }

    @Override
    public String getSpecies() {
        return "Dog";
    }


    @Override
    public double getCheckupFee() {
        return 300.0;
    }
}
