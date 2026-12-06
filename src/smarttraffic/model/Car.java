package smarttraffic.model;

/**
 * Subclass Car yang mewarisi Vehicle (Inheritance) dan meng-override getWeight() (Polymorphism).
 */
public class Car extends Vehicle {
    public Car(String id) {
        super(id);
    }

    @Override
    public double getWeight() {
        return 1.0;
    }

    @Override
    public String getTypeName() {
        return "Mobil";
    }
}
