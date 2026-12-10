package model;

public abstract class LabAsset {
    private String assetId;
    private String assetName;
    private String status; // e.g., Available, Issued, Under Maintenance

    public LabAsset(String assetId, String assetName, String status) {
        this.assetId = assetId;
        this.assetName = assetName;
        this.status = status;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getStatus() {
        return status;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getAssetCategory();

    public abstract String getSummaryLine();
}