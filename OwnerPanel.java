import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;


public class OwnerPanel extends JPanel {
    private Clinic clinic;

    private JTextField nameField = new JTextField();
    private JTextField phoneField = new JTextField();
    private JTextField addressField = new JTextField();
    private JTextField searchField = new JTextField(20);

    private DefaultTableModel tableModel;
    private JTable table;
    private ArrayList<Owner> shownOwners = new ArrayList<>();

    public OwnerPanel(Clinic clinic) {
        this.clinic = clinic;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        //form
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Owner Details"));
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Phone Number(digits only):"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

        //buttons
        JButton addButton = new JButton("Add Owner");
        JButton updateButton = new JButton("Update Selected Owner");
        JButton clearButton = new JButton("Clear Form");
        addButton.addActionListener(e -> addOwner());
        updateButton.addActionListener(e -> updateOwner());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(clearButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(buttonPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        //search 
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("View All");
        searchButton.addActionListener(e -> applySearch());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            applySearch();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        //table 
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(100);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // look: one line styles the whole screen, then the less important buttons turn black
        MainWindow.applyTheme(this);
        MainWindow.styleButton(clearButton, Color.BLACK);
        MainWindow.styleButton(showAllButton, Color.BLACK);

        refresh();
    }

    // Called by the main window every time this screen is shown
    public void refresh() {
        applySearch();
    }

    private void applySearch() {
        showOwners(clinic.searchOwners(searchField.getText()));
    }

    private void showOwners(ArrayList<Owner> list) {
        shownOwners = list;
        tableModel.setRowCount(0);

        for (Owner o : list) {
            tableModel.addRow(new Object[]
                {o.getId(), o.getName(), o.getPhone(), o.getAddress()});
        }
    }

   // automatically fills the form with the details of the owner you select from the table.
    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownOwners.size()) {
            return;
        }
        Owner o = shownOwners.get(row);
        nameField.setText(o.getName());
        phoneField.setText(o.getPhone());
        addressField.setText(o.getAddress());
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        table.clearSelection();
    }

   private void addOwner() {
    try {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        clinic.addOwner(name, phone, address);

        JOptionPane.showMessageDialog(this,
                "Owner added successfully.");

        clearForm();  //used to clear the form after adding a new owner
        searchField.setText(""); 
        applySearch();

    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
    }
}

   private void updateOwner() {
    int row = table.getSelectedRow();

    if (row < 0 || row >= shownOwners.size()) {
        JOptionPane.showMessageDialog(this,
                "Select an owner from the table first.",
                "No Selection", //ito yung title ng dialog box
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    Owner owner = shownOwners.get(row);

    try {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        clinic.updateOwner(owner, name, phone, address);

        JOptionPane.showMessageDialog(this,
                "Owner updated successfully.");

        clearForm();
        applySearch();

    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
    }
}
}
