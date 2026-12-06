package smarttraffic.model;

/**
 * Subclass Truck yang mewarisi Vehicle (Inheritance) dan meng-override getWeight() (Polymorphism).
 * Truk memiliki bobot lebih besar daripada motor dan mobil (BR-04).
 */
public class Truck extends Vehicle {
    public Truck(String id) {
        super(id);
    }

    @Override
    public double getWeight() {
        return 2.0;
    }

    @Override
    public String getTypeName() {
        return "Truk";
    }
}
