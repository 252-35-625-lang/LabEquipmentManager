package model;

public class HardwareEquipment extends LabAsset {
    private String labRoom;
    private double unitCost;

    public HardwareEquipment(String assetId, String assetName, String labRoom,
                             String status, double unitCost) {
        super(assetId, assetName, status);
        this.labRoom = labRoom;
        this.unitCost = unitCost;
    }

    public String getLabRoom() {
        return labRoom;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public void setLabRoom(String labRoom) {
        this.labRoom = labRoom;
    }

    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
    }

    @Override
    public String getAssetCategory() {
        return "Hardware Equipment";
    }

    @Override
    public String getSummaryLine() {
        return String.format("[%s] %s (%s) - %s | Cost: %.2f",
                getAssetId(), getAssetName(), labRoom, getStatus(), unitCost);
    }
}