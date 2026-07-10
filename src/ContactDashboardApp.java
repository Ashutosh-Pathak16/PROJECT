import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.regex.Pattern;

public class ContactDashboardApp extends Application {
    private final ObservableList<Contact> contactList = FXCollections.observableArrayList();
    private final TableView<Contact> table = new TableView<>();
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    public static class Contact {
        private final StringProperty name = new SimpleStringProperty(this, "name");
        private final StringProperty phone = new SimpleStringProperty(this, "phone");
        private final StringProperty email = new SimpleStringProperty(this, "email");

        public Contact(String name, String phone, String email) {
            setName(name);
            setPhone(phone);
            setEmail(email);
        }

        public StringProperty nameProperty() { return name; }
        public String getName() { return name.get(); }
        public void setName(String value) { name.set(value); }

        public StringProperty phoneProperty() { return phone; }
        public String getPhone() { return phone.get(); }
        public void setPhone(String value) { phone.set(value); }

        public StringProperty emailProperty() { return email; }
        public String getEmail() { return email.get(); }
        public void setEmail(String value) { email.set(value); }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Contact Management Dashboard");

        
        TextField searchField = new TextField();
        searchField.setPromptText("Search contacts by name, phone, or email...");
        FilteredList<Contact> filteredData = new FilteredList<>(contactList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(contact -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (contact.getName().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // Filter matches name
                } else if (contact.getPhone().contains(lowerCaseFilter)) {
                    return true; // Filter matches phone
                } else if (contact.getEmail().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // Filter matches email
                }
                return false; // No match found
            });
        });

        TableColumn<Contact, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        nameCol.setMinWidth(150);

        TableColumn<Contact, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(cellData -> cellData.getValue().phoneProperty());
        phoneCol.setMinWidth(120);

        TableColumn<Contact, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        emailCol.setMinWidth(200);

        table.setItems(filteredData);
        table.getColumns().addAll(nameCol, phoneCol, emailCol);
        table.setPlaceholder(new Label("No contacts found match your criteria."));
        
        VBox.setVgrow(table, Priority.ALWAYS);

        table.setRowFactory(tv -> {
            TableRow<Contact> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Contact selectedContact = row.getItem();
                    showEditDialog(primaryStage, selectedContact);
                }
            });
            return row;
        });

        TextField nameInput = new TextField();
        nameInput.setPromptText("Name");
        TextField phoneInput = new TextField();
        phoneInput.setPromptText("Phone (10 digits)");
        TextField emailInput = new TextField();
        emailInput.setPromptText("Email");

        Button addButton = new Button("Add Contact");
        Button deleteButton = new Button("Delete Selected");

        addButton.setOnAction(e -> {
            String name = nameInput.getText().trim();
            String phone = phoneInput.getText().trim();
            String email = emailInput.getText().trim();

            if (validateInput(name, phone, email, null)) {
                contactList.add(new Contact(name, phone, email));
                nameInput.clear();
                phoneInput.clear();
                emailInput.clear();
            }
        });

        deleteButton.setOnAction(e -> {
            Contact selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                contactList.remove(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select a contact to delete.");
            }
        });

        HBox inputBox = new HBox(10, nameInput, phoneInput, emailInput, addButton, deleteButton);
        inputBox.setPadding(new Insets(10, 0, 0, 0));

        
        VBox layout = new VBox(10, new Label("Search Workspace:"), searchField, table, inputBox);
        layout.setPadding(new Insets(15));

        Scene scene = new Scene(layout, 650, 500);
        primaryStage.setScene(scene);
        primaryStage.show();

        contactList.add(new Contact("Alice Smith", "9876543210", "alice@example.com"));
        contactList.add(new Contact("Bob Jones", "5551234567", "bob@domain.com"));
        contactList.add(new Contact("Charlie Brown", "4445556666", "charlie@peanuts.com"));
    }

    private void showEditDialog(Stage owner, Contact contact) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);
        dialog.setTitle("Edit Contact");

        TextField nameField = new TextField(contact.getName());
        TextField phoneField = new TextField(contact.getPhone());
        TextField emailField = new TextField(contact.getEmail());
        Button saveBtn = new Button("Save Changes");

        saveBtn.setOnAction(e -> {
            String newName = nameField.getText().trim();
            String newPhone = phoneField.getText().trim();
            String newEmail = emailField.getText().trim();

            if (validateInput(newName, newPhone, newEmail, contact)) {
                contact.setName(newName);
                contact.setPhone(newPhone);
                contact.setEmail(newEmail);
                dialog.close();
            }
        });

        VBox form = new VBox(10, 
            new Label("Name:"), nameField, 
            new Label("Phone:"), phoneField, 
            new Label("Email:"), emailField, 
            saveBtn
        );
        form.setPadding(new Insets(15));

        dialog.setScene(new Scene(form, 300, 280));
        dialog.showAndWait();
    }

    private boolean validateInput(String name, String phone, String email, Contact currentEditingContact) {
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "All fields must be filled out.");
            return false;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Phone number must be exactly 10 digits.");
            return false;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid Email formatting.");
            return false;
        }
        
        for (Contact c : contactList) {
            if (c != currentEditingContact && c.getPhone().equals(phone)) {
                showAlert(Alert.AlertType.ERROR, "Duplicate Error", "A contact with this phone number already exists.");
                return false;
            }
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String contents) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(contents);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}