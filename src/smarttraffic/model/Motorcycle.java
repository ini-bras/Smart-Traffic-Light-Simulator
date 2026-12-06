package smarttraffic.model;

/**
 * Subclass Motorcycle yang mewarisi Vehicle (Inheritance) dan meng-override getWeight() (Polymorphism).
 */
public class Motorcycle extends Vehicle {
    public Motorcycle(String id) {
        super(id);
    }

    @Override
    public double getWeight() {
        return 0.5;
    }

    @Override
    public String getTypeName() {
        return "Motor";
    }
}
