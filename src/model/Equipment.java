package model;
package model;

public class Equipment {
    private int equipmentId;
    private String name;
    private int totalQuantity;
    private int availableQuantity;
    private double rentalPrice;

    public Equipment(int equipmentId, String name, int totalQuantity, double rentalPrice) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.rentalPrice = rentalPrice;
    }

    public boolean rent(int quantity) {
        if (quantity > 0 && quantity <= availableQuantity) {
            availableQuantity -= quantity;
            return true;
        }
        return false;
    }

    public void returnEquipment(int quantity) {
        availableQuantity = Math.min(totalQuantity, availableQuantity + quantity);
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public double getRentalPrice() {
        return rentalPrice;
    }
}