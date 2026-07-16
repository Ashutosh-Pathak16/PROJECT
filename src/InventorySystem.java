import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

class Product {
    private String id;
    private String name;
    private int quantity;
    private double price;

    public Product(String id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    
    public String getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotalValue() { return quantity * price; }

    public void setName(String name) { this.name = name; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
}


class InventoryManager {
    private static InventoryManager instance;
    private final List<Product> products;

    private InventoryManager() {
        products = new ArrayList<>();
        
        products.add(new Product("P001", "Laptop", 10, 999.99));
        products.add(new Product("P002", "Wireless Mouse", 3, 24.99)); // Low stock trigger
        products.add(new Product("P003", "Mechanical Keyboard", 15, 89.99));
    }

    public static synchronized InventoryManager getInstance() {
        if (instance == null) {
            instance = new InstanceHolder().INSTANCE; // Lazy initialization defense
            instance = new InventoryManager();
        }
        return instance;
    }

    private static class InstanceHolder {
        private final InventoryManager INSTANCE = new InventoryManager();
    }

    public List<Product> getAllProducts() { return products; }
    
    public void addProduct(Product p) { products.add(p); }
    
    public void deleteProduct(String id) {
        products.removeIf(p -> p.getId().equals(id));
    }
}


class ProductTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "Name", "Quantity", "Price ($)", "Total Value ($)"};
    private List<Product> displayList;

    public ProductTableModel(List<Product> products) {
        this.displayList = new ArrayList<>(products);
    }

    public void updateData(List<Product> newList) {
        this.displayList = new ArrayList<>(newList);
        fireTableDataChanged(); // Forces UI to refresh dynamically
    }

    public Product getProductAt(int rowIndex) {
        return displayList.get(rowIndex);
    }

    @Override public int getRowCount() { return displayList.size(); }
    @Override public int getColumnCount() { return columnNames.length; }
    @Override public String getColumnName(int col) { return columnNames[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Product p = displayList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getId();
            case 1 -> p.getName();
            case 2 -> p.getQuantity();
            case 3 -> String.format("%.2f", p.getPrice());
            case 4 -> String.format("%.2f", p.getTotalValue());
            default -> null;
        };
    }
}


public class InventorySystem extends JFrame {
    private final InventoryManager manager = InventoryManager.getInstance();
    private final ProductTableModel tableModel;
    private final JTable table;

    
    private final JTextField txtId = new JTextField(10);
    private final JTextField txtName = new JTextField(10);
    private final JTextField txtQuantity = new JTextField(10);
    private final JTextField txtPrice = new JTextField(10);
    private final JTextField txtSearch = new JTextField(15);
    
    private final JLabel lblTotalInventoryValue = new JLabel("Total Value: $0.00");

    public InventorySystem() {
        setTitle("Enterprise Inventory Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tableModel = new ProductTableModel(manager.getAllProducts());
        table = new JTable(tableModel);
        setupConditionalFormatting();

        
        setLayout(new BorderLayout(10, 10));
        add(createSearchPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createFormPanel(), BorderLayout.WEST);
        add(createFooterPanel(), BorderLayout.SOUTH);

        updateTotalValueLabel();
    }

    
    private void setupConditionalFormatting() {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, 
                                                           boolean isSelected, boolean hasFocus, 
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                
                ProductTableModel model = (ProductTableModel) t.getModel();
                Product p = model.getProductAt(row);

                if (isSelected) {
                    c.setBackground(t.getSelectionBackground());
                    c.setForeground(t.getSelectionForeground());
                } else if (p.getQuantity() < 5) {
                    c.setBackground(new Color(255, 204, 204)); // Soft red highlight
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(t.getBackground());
                    c.setForeground(t.getForeground());
                }
                return c;
            }
        });
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));
        panel.add(new JLabel("Search by Name/ID:"));
        panel.add(txtSearch);

        
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String query = txtSearch.getText().toLowerCase().trim();
                List<Product> filtered = manager.getAllProducts().stream()
                        .filter(p -> p.getName().toLowerCase().contains(query) || p.getId().toLowerCase().contains(query))
                        .collect(Collectors.toList());
                tableModel.updateData(filtered);
            }
        });
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Product Operations"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        
        addComponent(panel, new JLabel("Product ID:"), gbc, 0, 0);
        addComponent(panel, txtId, gbc, 1, 0);
        addComponent(panel, new JLabel("Product Name:"), gbc, 0, 1);
        addComponent(panel, txtName, gbc, 1, 1);
        addComponent(panel, new JLabel("Quantity:"), gbc, 0, 2);
        addComponent(panel, txtQuantity, gbc, 1, 2);
        addComponent(panel, new JLabel("Price ($):"), gbc, 0, 3);
        addComponent(panel, txtPrice, gbc, 1, 3);

        
        JButton btnAdd = new JButton("Add / Update");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnClear = new JButton("Clear Form");

        gbc.gridwidth = 2;
        addComponent(panel, btnAdd, gbc, 0, 4);
        addComponent(panel, btnDelete, gbc, 0, 5);
        addComponent(panel, btnClear, gbc, 0, 6);

       
        btnAdd.addActionListener(e -> handleAddOrUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());

        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                Product p = tableModel.getProductAt(table.getSelectedRow());
                txtId.setText(p.getId());
                txtId.setEditable(false); // ID is primary key, cannot alter on update
                txtName.setText(p.getName());
                txtQuantity.setText(String.valueOf(p.getQuantity()));
                txtPrice.setText(String.valueOf(p.getPrice()));
            }
        });

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalInventoryValue.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(lblTotalInventoryValue);
        return panel;
    }

    
    private void handleAddOrUpdate() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String qtyStr = txtQuantity.getText().trim();
        String priceStr = txtPrice.getText().trim();

        
        if (id.isEmpty() || name.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int quantity;
        double price;

        try {
            quantity = Integer.parseInt(qtyStr);
            price = Double.parseDouble(priceStr);

            
            if (quantity < 0 || price < 0) {
                JOptionPane.showMessageDialog(this, "Quantity and Price must be greater than or equal to 0.", "Logic Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer and Price must be a decimal.", "Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        Product existing = manager.getAllProducts().stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst().orElse(null);

        if (existing != null) {
            existing.setName(name);
            existing.setQuantity(quantity);
            existing.setPrice(price);
        } else {
            if (!txtId.isEditable()) {
                JOptionPane.showMessageDialog(this, "Cannot change Primary ID key during an add operation.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            manager.addProduct(new Product(id, name, quantity, price));
        }

        refreshUIState();
        clearForm();
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table to delete.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product p = tableModel.getProductAt(selectedRow);
        manager.deleteProduct(p.getId());
        
        refreshUIState();
        clearForm();
    }

    private void clearForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtName.setText("");
        txtQuantity.setText("");
        txtPrice.setText("");
        table.clearSelection();
    }

    private void refreshUIState() {
        tableModel.updateData(manager.getAllProducts());
        updateTotalValueLabel();
    }

    private void updateTotalValueLabel() {
        double total = manager.getAllProducts().stream().mapToDouble(Product::getTotalValue).sum();
        lblTotalInventoryValue.setText(String.format("Total Value: $%.2f", total));
    }

    private void addComponent(JPanel p, Component c, GridBagConstraints gbc, int x, int y) {
        gbc.gridx = x;
        gbc.gridy = y;
        p.add(c, gbc);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventorySystem().setVisible(true));
    }
}