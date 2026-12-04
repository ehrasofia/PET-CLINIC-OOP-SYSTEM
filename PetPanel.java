import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Screen 2: add, update, view and search pets.
 */
public class PetPanel extends JPanel {
    private Clinic clinic;

    private JComboBox<String> speciesBox = new JComboBox<>(new String[]{"Dog", "Cat", "Other"});
    private JTextField nameField = new JTextField();
    private JTextField ageField = new JTextField();
    private JTextField breedField = new JTextField();
    private JComboBox<Owner> ownerBox = new JComboBox<>();
    private JTextField searchField = new JTextField(20);

    private DefaultTableModel tableModel;
    private JTable table;
    private ArrayList<Pet> shownPets = new ArrayList<>();

    public PetPanel(Clinic clinic) {
        this.clinic = clinic;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ----- form -----
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Pet Details"));
        formPanel.add(new JLabel("Species:"));
        formPanel.add(speciesBox);
        formPanel.add(new JLabel("Pet Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Age (total months):"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("Breed / Type (e.g., Aspin, Rabbit):"));
        formPanel.add(breedField);
        formPanel.add(new JLabel("Owner:"));
        formPanel.add(ownerBox);

        // ----- buttons -----
        JButton addButton = new JButton("Add Pet");
        JButton updateButton = new JButton("Update Selected Pet");
        JButton clearButton = new JButton("Clear Form");
        addButton.addActionListener(e -> addPet());
        updateButton.addActionListener(e -> updatePet());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(clearButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(buttonPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // ----- search -----
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchButton.addActionListener(e -> applySearch());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            applySearch();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (name, species, breed, owner):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // ----- table -----
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Species", "Age", "Breed / Type", "Owner"}, 0) {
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
        ownerBox.removeAllItems();
        for (Owner o : clinic.getOwners()) {
            ownerBox.addItem(o);
        }
        ownerBox.setSelectedIndex(-1);
        applySearch();
    }

    private void applySearch() {
        showPets(clinic.searchPets(searchField.getText()));
    }

    private void showPets(ArrayList<Pet> list) {
        shownPets = list;
        tableModel.setRowCount(0);
        for (Pet p : list) {
            // POLYMORPHISM: p is a Pet, but getSpecies() and getCareInfo()
            // run the version of the real object (Dog, Cat or OtherPet)
           tableModel.addRow(new Object[]{"PET-" + String.format("%04d", p.getId()),
        p.getName(), p.getSpecies(), p.getAge(),
        p.getBreed(), p.getOwner().getName()});
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownPets.size()) {
            return;
        }
        Pet p = shownPets.get(row);
        speciesBox.setSelectedItem(p.getSpecies());
        nameField.setText(p.getName());
        ageField.setText(String.valueOf(p.getAge()));
        breedField.setText(p.getBreed());
        ownerBox.setSelectedItem(p.getOwner());
       
    }

    private void clearForm() {
        speciesBox.setSelectedIndex(0);
        nameField.setText("");
        ageField.setText("");
        breedField.setText("");
        ownerBox.setSelectedIndex(-1);
        table.clearSelection();
    }

    private void addPet() {
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            String species = (String) speciesBox.getSelectedItem();
            Owner owner = (Owner) ownerBox.getSelectedItem();
            clinic.addPet(species, nameField.getText(), age, breedField.getText(), owner);
            JOptionPane.showMessageDialog(this, "Pet added successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            searchField.setText("");
            applySearch();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a whole number (example: 3).",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePet() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownPets.size()) {
            JOptionPane.showMessageDialog(this, "Please select a pet from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pet pet = shownPets.get(row);
        String species = (String) speciesBox.getSelectedItem();
        if (!pet.getSpecies().equals(species)) {
            JOptionPane.showMessageDialog(this,
                    "Species cannot be changed. Please add a new pet instead.",
                    "Cannot Update", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            Owner owner = (Owner) ownerBox.getSelectedItem();
            clinic.updatePet(pet, nameField.getText(), age, breedField.getText(), owner);
            JOptionPane.showMessageDialog(this, "Pet updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            applySearch();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a whole number (example: 3).",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
