package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.HardwareEquipment;
import service.EquipmentService;

public class EquipmentManagerGUI extends JFrame {
    private final EquipmentService service = new EquipmentService();

    // Dark Slate Dashboard Palette
    private static final Color BG_WINDOW = new Color(10, 15, 26);
    private static final Color BG_CARD = new Color(18, 26, 42);
    private static final Color BG_INPUT = new Color(27, 38, 59);
    private static final Color BG_ROW_ALT = new Color(22, 32, 50);
    private static final Color BG_ROW_SEL = new Color(26, 52, 86);
    private static final Color BORDER_CARD = new Color(43, 58, 82);
    private static final Color BORDER_INPUT = new Color(56, 74, 102);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);

    // Action & Status Colors
    private static final Color BTN_SEARCH_BLUE = new Color(37, 99, 235);
    private static final Color BTN_SHOW_ALL = new Color(41, 53, 72);
    private static final Color BTN_ADD_GREEN = new Color(16, 185, 129);
    private static final Color BTN_UPDATE_INDIGO = new Color(79, 70, 229);
    private static final Color BTN_DELETE_RED = new Color(219, 39, 119);
    private static final Color BTN_FIND_SLATE = new Color(51, 65, 85);
    private static final Color BTN_CLEAR_DARK = new Color(30, 41, 59);

    private static final Color STATUS_AVAILABLE = new Color(16, 185, 129);
    private static final Color STATUS_ISSUED = new Color(56, 189, 248);
    private static final Color STATUS_MAINTENANCE = new Color(245, 158, 11);

    private JTextField txtAssetId;
    private JTextField txtAssetName;
    private JTextField txtLabRoom;
    private JComboBox<String> cmbStatus;
    private JTextField txtUnitCost;
    private JTextField txtSearch;

    private JTable equipmentTable;
    private DefaultTableModel tableModel;
    private JLabel lblTotalItems;
    private JLabel lblAvailableItems;
    private JLabel lblTotalValue;

    public EquipmentManagerGUI() {
        setTitle("Campus Lab & Hardware Asset Manager");
        setSize(1220, 720);
        setMinimumSize(new Dimension(1000, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_WINDOW);

        initComponents();
        refreshTable(service.getAllEquipment());
        setVisible(true);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_WINDOW);
        root.setBorder(new EmptyBorder(14, 18, 14, 18));

        // --- TOP SECTION: Title + Dashboard Badge + Search Card ---
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        titleRow.setOpaque(false);

        JLabel iconBox = new JLabel("⛨", SwingConstants.CENTER);
        iconBox.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconBox.setForeground(STATUS_ISSUED);
        iconBox.setOpaque(true);
        iconBox.setBackground(new Color(56, 189, 248, 25));
        iconBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(56, 189, 248, 90), 1),
                new EmptyBorder(3, 8, 3, 8)
        ));

        JLabel lblTitle = new JLabel("CAMPUS LAB & HARDWARE ASSET MANAGER");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblBadge = new JLabel("v2.1 • Dashboard");
        lblBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblBadge.setForeground(TEXT_MUTED);
        lblBadge.setOpaque(true);
        lblBadge.setBackground(BG_INPUT);
        lblBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CARD, 1),
                new EmptyBorder(3, 9, 3, 9)
        ));

        titleRow.add(iconBox);
        titleRow.add(lblTitle);
        titleRow.add(lblBadge);
        topSection.add(titleRow, BorderLayout.NORTH);

        // Quick Search / Filter Card
        RoundedPanel searchCard = new RoundedPanel(14, BG_CARD, BORDER_CARD);
        searchCard.setLayout(new BorderLayout(0, 8));
        searchCard.setBorder(new EmptyBorder(12, 16, 14, 16));

        JLabel lblSearchHeading = new JLabel("Quick Search / Filter");
        lblSearchHeading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearchHeading.setForeground(TEXT_PRIMARY);
        searchCard.add(lblSearchHeading, BorderLayout.NORTH);

        JPanel searchInputRow = new JPanel(new BorderLayout(10, 0));
        searchInputRow.setOpaque(false);

        txtSearch = createDarkTextField("Search assets by name, ID, lab room, or status...");
        JButton btnFilter = createActionButton("🔍 Search", BTN_SEARCH_BLUE, Color.WHITE);
        JButton btnShowAll = createActionButton("Show All", BTN_SHOW_ALL, TEXT_PRIMARY);

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(btnFilter);
        searchButtons.add(btnShowAll);

        searchInputRow.add(txtSearch, BorderLayout.CENTER);
        searchInputRow.add(searchButtons, BorderLayout.EAST);
        searchCard.add(searchInputRow, BorderLayout.CENTER);

        topSection.add(searchCard, BorderLayout.SOUTH);
        root.add(topSection, BorderLayout.NORTH);

        // --- CENTER SECTION: Equipment Details (Left) + Inventory Records (Right) ---
        JPanel centerPanel = new JPanel(new BorderLayout(14, 0));
        centerPanel.setOpaque(false);

        // Left Card: Equipment Details
        RoundedPanel formCard = new RoundedPanel(14, BG_CARD, BORDER_CARD);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setPreferredSize(new Dimension(415, 0));
        formCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JLabel lblFormTitle = new JLabel("Equipment Details");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblFormTitle.setForeground(TEXT_PRIMARY);
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel formFields = new JPanel(new GridLayout(5, 1, 0, 8));
        formFields.setOpaque(false);

        txtAssetId = createDarkTextField("Enter Asset ID");
        txtAssetName = createDarkTextField("Enter Equipment Name");
        txtLabRoom = createDarkTextField("Enter Lab Room");
        cmbStatus = createDarkComboBox(new String[]{"Available", "Issued", "Under Maintenance"});
        txtUnitCost = createDarkTextField("Enter Unit Cost (BDT)");

        formFields.add(createLabeledInput("Asset ID", txtAssetId));
        formFields.add(createLabeledInput("Equipment Name", txtAssetName));
        formFields.add(createLabeledInput("Lab Room", txtLabRoom));
        formFields.add(createLabeledInput("Status", cmbStatus));
        formFields.add(createLabeledInput("Unit Cost (BDT)", txtUnitCost));

        formCard.add(formFields, BorderLayout.CENTER);
        centerPanel.add(formCard, BorderLayout.WEST);

        // Right Card: Inventory Records
        RoundedPanel tableCard = new RoundedPanel(14, BG_CARD, BORDER_CARD);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblTableTitle = new JLabel("Inventory Records");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTableTitle.setForeground(TEXT_PRIMARY);
        tableCard.add(lblTableTitle, BorderLayout.NORTH);

        String[] columns = {"Asset ID", "Equipment Name", "Lab Room", "Status", "Unit Cost"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);
        configureTable(equipmentTable);

        JScrollPane scrollPane = new JScrollPane(equipmentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_CARD, 1));
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.setBackground(BG_CARD);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        root.add(centerPanel, BorderLayout.CENTER);

        // --- BOTTOM SECTION: 5 Action Buttons + Summary Stats ---
        JPanel bottomSection = new JPanel(new BorderLayout(0, 10));
        bottomSection.setOpaque(false);

        JPanel actionBar = new JPanel(new GridLayout(1, 5, 12, 0));
        actionBar.setOpaque(false);

        JButton btnAdd = createActionButton("+ Add Item", BTN_ADD_GREEN, Color.WHITE);
        JButton btnUpdate = createActionButton("↻ Update Item", BTN_UPDATE_INDIGO, Color.WHITE);
        JButton btnDelete = createActionButton("🗑 Delete Item", BTN_DELETE_RED, Color.WHITE);
        JButton btnFindId = createActionButton("🔍 Find by ID", BTN_FIND_SLATE, TEXT_PRIMARY);
        JButton btnClear = createActionButton("Clear Form", BTN_CLEAR_DARK, TEXT_PRIMARY);

        actionBar.add(btnAdd);
        actionBar.add(btnUpdate);
        actionBar.add(btnDelete);
        actionBar.add(btnFindId);
        actionBar.add(btnClear);
        bottomSection.add(actionBar, BorderLayout.NORTH);

        // Bottom Stats Strip
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        statsBar.setOpaque(false);

        lblTotalItems = new JLabel("Total Items: 0");
        lblTotalItems.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalItems.setForeground(TEXT_MUTED);

        lblAvailableItems = new JLabel("✔ Available: 0");
        lblAvailableItems.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAvailableItems.setForeground(STATUS_AVAILABLE);

        lblTotalValue = new JLabel("Total Value: 0.00 BDT");
        lblTotalValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalValue.setForeground(TEXT_PRIMARY);

        statsBar.add(lblTotalItems);
        statsBar.add(lblAvailableItems);
        statsBar.add(lblTotalValue);
        bottomSection.add(statsBar, BorderLayout.SOUTH);

        root.add(bottomSection, BorderLayout.SOUTH);
        add(root);

        // --- LISTENERS ---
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

    // --- STYLING HELPERS ---

    private JPanel createLabeledInput(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JTextField createDarkTextField(String placeholderOrHint) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(STATUS_ISSUED);
        tf.setToolTipText(placeholderOrHint);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    private JComboBox<String> createDarkComboBox(String[] options) {
        JComboBox<String> combo = new JComboBox<>(options);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_INPUT, 1));
        return combo;
    }

    private JButton createActionButton(String text, Color baseColor, Color textColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(baseColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 14, 9, 14));

        Color hover = baseColor.brighter();
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
        return button;
    }

    private void configureTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_CARD);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(BG_ROW_SEL);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(BG_INPUT);
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CARD));

        DefaultTableCellRenderer textRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? BG_CARD : BG_ROW_ALT);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 3) {
                table.getColumnModel().getColumn(i).setCellRenderer(textRenderer);
            }
        }
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusPillRenderer());
    }

    private class StatusPillRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            rowPanel.setBackground(isSelected ? BG_ROW_SEL : (row % 2 == 0 ? BG_CARD : BG_ROW_ALT));

            String status = value != null ? value.toString() : "";
            Color pillColor;
            if ("Available".equalsIgnoreCase(status)) {
                pillColor = STATUS_AVAILABLE;
            } else if ("Issued".equalsIgnoreCase(status)) {
                pillColor = STATUS_ISSUED;
            } else {
                pillColor = STATUS_MAINTENANCE;
            }

            JLabel pill = new JLabel(status) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 38));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                    g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 130));
                    g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setForeground(pillColor);
            pill.setBorder(new EmptyBorder(3, 10, 3, 10));

            rowPanel.add(pill);
            return rowPanel;
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int arc;
        private final Color fill;
        private final Color border;

        RoundedPanel(int arc, Color fill, Color border) {
            this.arc = arc;
            this.fill = fill;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            g2.setColor(border);
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- BUSINESS LOGIC HANDLERS ---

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
                    String.format("%.2f BDT", item.getUnitCost())
            });
        }
        updateStatsLabel();
    }

    private void updateStatsLabel() {
        int totalItems = service.getAllEquipment().size();
        int availableItems = service.getAvailableCount();
        double totalValue = service.getTotalInventoryValue();

        lblTotalItems.setText("Total Items: " + totalItems);
        lblAvailableItems.setText("✔ Available: " + availableItems);
        lblTotalValue.setText(String.format("Total Value: %.2f BDT", totalValue));
    }

    private void loadSelectedRow() {
        int row = equipmentTable.getSelectedRow();
        if (row >= 0) {
            txtAssetId.setText(tableModel.getValueAt(row, 0).toString());
            txtAssetName.setText(tableModel.getValueAt(row, 1).toString());
            txtLabRoom.setText(tableModel.getValueAt(row, 2).toString());
            cmbStatus.setSelectedItem(tableModel.getValueAt(row, 3).toString());
            String cleanCost = tableModel.getValueAt(row, 4).toString().replace(" BDT", "").trim();
            txtUnitCost.setText(cleanCost);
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