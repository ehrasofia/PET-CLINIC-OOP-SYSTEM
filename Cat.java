
public class Cat extends Pet {

    public Cat(int id, String name, int age, String breed, Owner owner) {
        super(id, name, age, breed, owner);
    }

    @Override
    public String getSpecies() {
        return "Cat";
    }


    @Override
    public double getCheckupFee() {
        return 250.0;
    }
}
