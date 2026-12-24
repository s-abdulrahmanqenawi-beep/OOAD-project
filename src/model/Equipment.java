package model;

public class Equipment {
    private int equipmentId;
    private String itemName;
    private int totalQuantity;
    private int availableQuantity;
    private double rentalFee;

    public Equipment(int equipmentId, String itemName, int totalQuantity, double rentalFee) {
        this.equipmentId = equipmentId;
        this.itemName = itemName;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.rentalFee = rentalFee;
    }

    public boolean isAvailable(int quantity) {
        return quantity > 0 && quantity <= availableQuantity;
    }

    public boolean rent(int quantity) {
        if (isAvailable(quantity)) {
            availableQuantity -= quantity;
            return true;
        }
        return false;
    }

    public void returnEquipment(int quantity) {
        if (quantity > 0) {
            availableQuantity = Math.min(totalQuantity, availableQuantity + quantity);
        }
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getName() {
        return itemName;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public double getRentalFee() {
        return rentalFee;
    }

    public double getRentalPrice() {
        return rentalFee;
    }

    @Override
    public String toString() {
        return itemName + " (" + rentalFee + " EGP | Avail: " + availableQuantity + "/" + totalQuantity + ")";
    }
}