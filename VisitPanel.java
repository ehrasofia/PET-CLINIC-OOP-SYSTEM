import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;


public class VisitPanel extends JPanel {
    private Clinic clinic;

    private JComboBox<Pet> petBox = new JComboBox<>();
    private JComboBox<ServiceType> serviceBox = new JComboBox<>(ServiceType.values());
    {
        serviceBox.setSelectedIndex(-1);
    }
    private JTextField dateField = new JTextField();
    private JTextField notesField = new JTextField();
    private JTextField searchField = new JTextField(20);
    private JLabel billLabel = new JLabel("Select a visit to see its bill.");
    private JLabel totalLabel = new JLabel();

    private DefaultTableModel tableModel;
    private JTable table;
    private ArrayList<Visit> shownVisits = new ArrayList<>();

    public VisitPanel(Clinic clinic) {
        this.clinic = clinic;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        //  form 
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New Visit"));
        formPanel.add(new JLabel("Pet:"));
        formPanel.add(petBox);
        formPanel.add(new JLabel("Service:"));
        formPanel.add(serviceBox);
        formPanel.add(new JLabel("Date (yyyy-mm-dd):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Notes (optional):"));
        formPanel.add(notesField);

        // buttons 
        JButton recordButton = new JButton("Record Visit");
        JButton paidButton = new JButton("Mark Selected as Paid");
        JButton clearButton = new JButton("Clear Form");
        JButton updateButton = new JButton("Update Visit");
        recordButton.addActionListener(e -> recordVisit());
        paidButton.addActionListener(e -> markSelectedPaid());
        clearButton.addActionListener(e -> clearForm());
        updateButton.addActionListener(e -> updateSelectedVisit());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(recordButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(paidButton);
        buttonPanel.add(clearButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(buttonPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        //search
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchButton.addActionListener(e -> applySearch());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            applySearch();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (pet, owner, service, date):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        //table 
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Date", "Pet", "Owner", "Service", "Notes", "Bill (PHP)", "Status"}, 0) {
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
                loadSelectedVisit();
                showBillOfSelection();
            }
        });
    
        // bottom part: bill details and total
        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 5));
        bottom.add(billLabel);
        bottom.add(totalLabel);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // look: one line styles the whole screen, then the less important buttons turn black
        MainWindow.applyTheme(this);
        MainWindow.styleButton(clearButton, Color.BLACK);
        MainWindow.styleButton(showAllButton, Color.BLACK);

        refresh();
    }

    // Refreshes the pet dropdown and table with the latest records.
    public void refresh() {
        petBox.removeAllItems();
        for (Pet p : clinic.getPets()) {
            petBox.addItem(p);
        }
        applySearch();
    }

    private void applySearch() {
    // Get the matching visits from the search field
    shownVisits = clinic.searchVisits(searchField.getText());

    // Clear the old records from the table
    tableModel.setRowCount(0);

    // Add the matching visits to the table
    for (Visit visit : shownVisits) {
        Object[] row = {
            visit.getFormattedId(),
            visit.getDate(),
            visit.getPet().getName(),
            visit.getPet().getOwner().getName(),
            visit.getService().getLabel(),
            visit.getNotes(),
            String.format("%.2f", visit.getBillAmount()),
            visit.getStatus()
        };

        tableModel.addRow(row);
    }

    // Show the default bill message
    billLabel.setText("Select a visit to view its bill.");

    // Display the total unpaid amount
    double total = clinic.getTotalUnpaid();
    totalLabel.setText("Total unpaid: PHP " + String.format("%.2f", total));
}

    private void showBillOfSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownVisits.size()) {
            return;
        }
        Visit v = shownVisits.get(row);
        // The bill is read through the Billable interface
        Billable bill = v;
        billLabel.setText("Bill: " + bill.getBillDescription()
                + " = PHP " + String.format("%.2f", bill.getBillAmount())
                + " (service PHP " + String.format("%.2f", v.getService().getPrice())
                + " + checkup PHP " + String.format("%.2f", v.getPet().getCheckupFee()) + ")");
    }

   private void clearForm() {
    petBox.setSelectedIndex(-1);
    serviceBox.setSelectedIndex(-1);
    dateField.setText("");
    notesField.setText("");
    table.clearSelection();
    billLabel.setText("Select a visit to view its bill.");
}

   private void recordVisit() {
    try {
        Pet pet = (Pet) petBox.getSelectedItem();
        ServiceType service = (ServiceType) serviceBox.getSelectedItem();
        String date = dateField.getText().trim();
        Visit visit = clinic.addVisit(pet, service, date, notesField.getText());

        JOptionPane.showMessageDialog(this,
                "Visit recorded.\nBill: " + visit.getBillDescription()
                        + " = PHP " + String.format("%.2f", visit.getBillAmount()),
                "Success", JOptionPane.INFORMATION_MESSAGE);

        clearForm();
        searchField.setText("");
        applySearch();

    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }
}

    private void markSelectedPaid() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownVisits.size()) {
            JOptionPane.showMessageDialog(this, "Please select a visit from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Visit visit = shownVisits.get(row);
        if (visit.isPaid()) {
            JOptionPane.showMessageDialog(this, "This visit is already paid.",
                    "Already Paid", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        visit.markPaid();
        JOptionPane.showMessageDialog(this,
                "Payment received: PHP " + String.format("%.2f", visit.getBillAmount()),
                "Success", JOptionPane.INFORMATION_MESSAGE);
        applySearch();
    }

    private void loadSelectedVisit() {
        int row = table.getSelectedRow();

        if (row < 0 || row >= shownVisits.size()) {
            return;
        }

        Visit visit = shownVisits.get(row);

        // Display the selected visit's information
        dateField.setText(visit.getDate().toString());
        notesField.setText(visit.getNotes());

        serviceBox.setSelectedItem(visit.getService());

        // Find the matching pet in the dropdown using its ID
        for (int i = 0; i < petBox.getItemCount(); i++) {
            Pet pet = petBox.getItemAt(i);

            if (pet.getId() == visit.getPet().getId()) {
                petBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void updateSelectedVisit() {
    int row = table.getSelectedRow();

    if (row < 0 || row >= shownVisits.size()) {
        JOptionPane.showMessageDialog(this,
                "Please select a visit to update.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        Visit visit = shownVisits.get(row);

        Pet pet = (Pet) petBox.getSelectedItem();
        ServiceType service = (ServiceType) serviceBox.getSelectedItem();
        String date = dateField.getText().trim();        
        String notes = notesField.getText();

        // Update the selected visit
        visit.setPet(pet);
        visit.setService(service);
        visit.setDate(date);
        visit.setNotes(notes);

        // Update the displayed table row
        tableModel.setValueAt(visit.getDate(), row, 1);
        tableModel.setValueAt(visit.getPet().getName(), row, 2);
        tableModel.setValueAt(visit.getPet().getOwner().getName(), row, 3);
        tableModel.setValueAt(visit.getService().getLabel(), row, 4);
        tableModel.setValueAt(visit.getNotes(), row, 5);
        tableModel.setValueAt(
                String.format("%.2f", visit.getBillAmount()), row, 6);

        // Update bill details
        showBillOfSelection();

        JOptionPane.showMessageDialog(this,
                "Visit updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

    }  catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
    }
}
}
