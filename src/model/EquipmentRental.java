package model;

public class EquipmentRental {
    private Equipment equipment;
    private int quantity;
    private double subTotal;

    public EquipmentRental(Equipment equipment, int quantity) {
        if (equipment == null || quantity <= 0) {
            throw new IllegalArgumentException("Valid equipment and positive quantity are required.");
        }
        this.equipment = equipment;
        this.quantity = quantity;
        this.subTotal = Math.round(equipment.getRentalFee() * quantity * 100.0) / 100.0;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubTotal() {
        return subTotal;
    }

    @Override
    public String toString() {
        return equipment.getItemName() + " x" + quantity + " = " + subTotal + " EGP";
    }
}