package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.HardwareEquipment;

public class EquipmentService {
    private final List<HardwareEquipment> equipmentList = new ArrayList<>();
    private static final String DATA_FILE = "lab_equipment_data.csv";

    public EquipmentService() {
        loadFromFile();
    }

    public boolean addEquipment(HardwareEquipment item) {
        if (findById(item.getAssetId()) != null) {
            return false;
        }
        equipmentList.add(item);
        saveToFile();
        return true;
    }

    public List<HardwareEquipment> getAllEquipment() {
        return new ArrayList<>(equipmentList);
    }

    public HardwareEquipment findById(String assetId) {
        for (HardwareEquipment item : equipmentList) {
            if (item.getAssetId().equalsIgnoreCase(assetId)) {
                return item;
            }
        }
        return null;
    }

    public List<HardwareEquipment> searchByKeyword(String keyword) {
        String lower = keyword.trim().toLowerCase();
        List<HardwareEquipment> matched = new ArrayList<>();
        for (HardwareEquipment item : equipmentList) {
            if (item.getAssetId().toLowerCase().contains(lower)
                    || item.getAssetName().toLowerCase().contains(lower)
                    || item.getLabRoom().toLowerCase().contains(lower)
                    || item.getStatus().toLowerCase().contains(lower)) {
                matched.add(item);
            }
        }
        return matched;
    }

    public boolean updateEquipment(String assetId, String assetName, String labRoom,
                                   String status, double unitCost) {
        HardwareEquipment item = findById(assetId);
        if (item == null) {
            return false;
        }
        item.setAssetName(assetName);
        item.setLabRoom(labRoom);
        item.setStatus(status);
        item.setUnitCost(unitCost);
        saveToFile();
        return true;
    }

    public boolean deleteEquipment(String assetId) {
        HardwareEquipment item = findById(assetId);
        if (item == null) {
            return false;
        }
        equipmentList.remove(item);
        saveToFile();
        return true;
    }

    public int getAvailableCount() {
        int count = 0;
        for (HardwareEquipment item : equipmentList) {
            if ("Available".equalsIgnoreCase(item.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public double getTotalInventoryValue() {
        double total = 0.0;
        for (HardwareEquipment item : equipmentList) {
            total += item.getUnitCost();
        }
        return total;
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (HardwareEquipment item : equipmentList) {
                writer.printf("%s,%s,%s,%s,%.2f%n",
                        escapeCsv(item.getAssetId()),
                        escapeCsv(item.getAssetName()),
                        escapeCsv(item.getLabRoom()),
                        escapeCsv(item.getStatus()),
                        item.getUnitCost());
            }
        } catch (IOException ignored) {
            // Keep UI functional even if file write is restricted
        }
    }

    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length == 5) {
                    try {
                        double cost = Double.parseDouble(parts[4].trim());
                        equipmentList.add(new HardwareEquipment(
                                parts[0].trim(),
                                parts[1].trim(),
                                parts[2].trim(),
                                parts[3].trim(),
                                cost
                        ));
                    } catch (NumberFormatException ignored) {
                        // Skip malformed row
                    }
                }
            }
        } catch (IOException ignored) {
            // Ignore unreadable file on startup
        }
    }

    private String escapeCsv(String value) {
        return value.replace(",", " ");
    }
}