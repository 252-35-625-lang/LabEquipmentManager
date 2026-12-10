package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.HardwareEquipment;
import service.EquipmentService;

public class EquipmentManagerGUI extends JFrame {
    private final EquipmentService service = new EquipmentService();

    private JTextField txtAssetId;
    private JTextField txtAssetName;
    private JTextField txtLabRoom;
    private JComboBox<String> cmbStatus;
    private JTextField txtUnitCost;
    private JTextField txtSearch;

    private JTable equipmentTable;
    private DefaultTableModel tableModel;
    private JLabel lblStats;

    public EquipmentManagerGUI() {
        setTitle("Campus Lab & Hardware Asset Manager");
        setSize(1150, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        refreshTable(service.getAllEquipment());
        setVisible(true);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top Header + Live Search
        JPanel topPanel = new JPanel(new BorderLayout(10, 8));
        JLabel titleLabel = new JLabel("CAMPUS LAB & HARDWARE ASSET MANAGER", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBorder(BorderFactory.createTitledBorder("Quick Search / Filter"));
        txtSearch = new JTextField();
        txtSearch.setToolTipText("Search by ID, equipment name, lab room, or status");
        JButton btnFilter = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchBar.add(new JLabel(" Keyword: "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchActions.add(btnFilter);
        searchActions.add(btnShowAll);
        searchBar.add(searchActions, BorderLayout.EAST);
        topPanel.add(searchBar, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Center Split: Left Form + Right Table
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 14));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Equipment Details"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        txtAssetId = new JTextField();
        txtAssetName = new JTextField();
        txtLabRoom = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"Available", "Issued", "Under Maintenance"});
        txtUnitCost = new JTextField();

        formPanel.add(new JLabel("Asset ID:"));
        formPanel.add(txtAssetId);
        formPanel.add(new JLabel("Equipment Name:"));
        formPanel.add(txtAssetName);
        formPanel.add(new JLabel("Lab Room:"));
        formPanel.add(txtLabRoom);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cmbStatus);
        formPanel.add(new JLabel("Unit Cost (BDT):"));
        formPanel.add(txtUnitCost);

        String[] columns = {"Asset ID", "Equipment Name", "Lab Room", "Status", "Unit Cost"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);
        equipmentTable.setRowHeight(24);
        equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = new JScrollPane(equipmentTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Inventory Records"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, tableScroll);
        splitPane.setDividerLocation(420);
        splitPane.setResizeWeight(0.38);
        root.add(splitPane, BorderLayout.CENTER);

        // Bottom: Action Buttons + Summary Bar
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton btnAdd = new JButton("Add Item");
        JButton btnUpdate = new JButton("Update Item");
        JButton btnDelete = new JButton("Delete Item");
        JButton btnFindId = new JButton("Find by ID");
        JButton btnClear = new JButton("Clear Form");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnFindId);
        buttonPanel.add(btnClear);
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);

        lblStats = new JLabel();
        lblStats.setFont(new Font("SansSerif", Font.BOLD, 13));
        bottomPanel.add(lblStats, BorderLayout.SOUTH);

        root.add(bottomPanel, BorderLayout.SOUTH);
        add(root);

        // Event Listeners
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnFindId.addActionListener(e -> handleFindById());
        btnClear.addActionListener(e -> clearForm());
        btnFilter.addActionListener(e -> handleKeywordSearch());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable(service.getAllEquipment());
        });
        txtSearch.addActionListener(e -> handleKeywordSearch());

        equipmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRow();
            }
        });
    }

    private void handleAdd() {
        Double cost = parseAndValidateInputs();
        if (cost == null) {
            return;
        }

        HardwareEquipment item = new HardwareEquipment(
                txtAssetId.getText().trim(),
                txtAssetName.getText().trim(),
                txtLabRoom.getText().trim(),
                (String) cmbStatus.getSelectedItem(),
                cost
        );

        if (service.addEquipment(item)) {
            refreshTable(service.getAllEquipment());
            clearForm();
            JOptionPane.showMessageDialog(this, "Equipment added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Asset ID already exists!", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        Double cost = parseAndValidateInputs();
        if (cost == null) {
            return;
        }

        boolean updated = service.updateEquipment(
                txtAssetId.getText().trim(),
                txtAssetName.getText().trim(),
                txtLabRoom.getText().trim(),
                (String) cmbStatus.getSelectedItem(),
                cost
        );

        if (updated) {
            refreshTable(service.getAllEquipment());
            clearForm();
            JOptionPane.showMessageDialog(this, "Equipment updated successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "No equipment found with this Asset ID.", "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        String id = txtAssetId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter or select an Asset ID to delete.");
            return;
        }

        HardwareEquipment target = service.findById(id);
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Equipment not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete '" + target.getAssetName() + "' (" + target.getAssetId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION && service.deleteEquipment(id)) {
            refreshTable(service.getAllEquipment());
            clearForm();
            JOptionPane.showMessageDialog(this, "Equipment deleted.");
        }
    }

    private void handleFindById() {
        String id = txtAssetId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Asset ID to search.");
            return;
        }

        HardwareEquipment item = service.findById(id);
        if (item == null) {
            JOptionPane.showMessageDialog(this, "No item found with ID: " + id);
            return;
        }

        txtAssetId.setText(item.getAssetId());
        txtAssetName.setText(item.getAssetName());
        txtLabRoom.setText(item.getLabRoom());
        cmbStatus.setSelectedItem(item.getStatus());
        txtUnitCost.setText(String.valueOf(item.getUnitCost()));
    }

    private void handleKeywordSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            refreshTable(service.getAllEquipment());
        } else {
            refreshTable(service.searchByKeyword(keyword));
        }
    }

    private Double parseAndValidateInputs() {
        String id = txtAssetId.getText().trim();
        String name = txtAssetName.getText().trim();
        String room = txtLabRoom.getText().trim();
        String costText = txtUnitCost.getText().trim();

        if (id.isEmpty() || name.isEmpty() || room.isEmpty() || costText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try {
            double cost = Double.parseDouble(costText);
            if (cost < 0) {
                JOptionPane.showMessageDialog(this, "Unit cost cannot be negative.", "Invalid Cost", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return cost;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric cost.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void refreshTable(List<HardwareEquipment> items) {
        tableModel.setRowCount(0);
        for (HardwareEquipment item : items) {
            tableModel.addRow(new Object[]{
                    item.getAssetId(),
                    item.getAssetName(),
                    item.getLabRoom(),
                    item.getStatus(),
                    String.format("%.2f", item.getUnitCost())
            });
        }
        updateStatsLabel();
    }

    private void updateStatsLabel() {
        int totalItems = service.getAllEquipment().size();
        int availableItems = service.getAvailableCount();
        double totalValue = service.getTotalInventoryValue();
        lblStats.setText(String.format("Total Items: %d   |   Available: %d   |   Total Value: %.2f BDT",
                totalItems, availableItems, totalValue));
    }

    private void loadSelectedRow() {
        int row = equipmentTable.getSelectedRow();
        if (row >= 0) {
            txtAssetId.setText(tableModel.getValueAt(row, 0).toString());
            txtAssetName.setText(tableModel.getValueAt(row, 1).toString());
            txtLabRoom.setText(tableModel.getValueAt(row, 2).toString());
            cmbStatus.setSelectedItem(tableModel.getValueAt(row, 3).toString());
            txtUnitCost.setText(tableModel.getValueAt(row, 4).toString());
        }
    }

    private void clearForm() {
        txtAssetId.setText("");
        txtAssetName.setText("");
        txtLabRoom.setText("");
        cmbStatus.setSelectedIndex(0);
        txtUnitCost.setText("");
        equipmentTable.clearSelection();
    }
}