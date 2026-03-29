package com.hotelmanagement.ui;

import com.hotelmanagement.model.Employee;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EmployeeManagementPane {
    private final BorderPane root;
    private final TableView<Employee> table;
    private final TextField nameField;
    private final TextField emailField;
    private final TextField phoneField;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final TextField roleField;

    public EmployeeManagementPane(DataStore dataStore) {
        this.root = new BorderPane();
        root.getStyleClass().add("tab-employee");
        this.table = new TableView<>();

        TableColumn<Employee, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Employee, String> usernameColumn = new TableColumn<>("Username");
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Employee, String> roleColumn = new TableColumn<>("Role");
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        table.getColumns().addAll(nameColumn, usernameColumn, roleColumn);
        table.setItems(dataStore.getEmployees());

        nameField = new TextField();
        emailField = new TextField();
        phoneField = new TextField();
        usernameField = new TextField();
        passwordField = new PasswordField();
        roleField = new TextField();

        VBox form = new VBox(8,
                labeledField("Full name", nameField),
                labeledField("Email", emailField),
                labeledField("Phone", phoneField),
                labeledField("Username", usernameField),
                labeledField("Password", passwordField),
                labeledField("Role", roleField)
        );
        form.setPadding(new Insets(10));

        Button newButton = new Button("New");
        Button saveButton = new Button("Save");
        Button deleteButton = new Button("Delete");

        HBox actions = new HBox(10, newButton, saveButton, deleteButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(10));

        VBox rightPane = new VBox(10, new Label("Employee Details"), form, actions);
        rightPane.setPadding(new Insets(10));

        root.setCenter(table);
        root.setRight(rightPane);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> populateForm(newVal));

        newButton.setOnAction(event -> {
            table.getSelectionModel().clearSelection();
            clearForm();
        });

        saveButton.setOnAction(event -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            String name = valueOrEmpty(nameField.getText());
            String email = valueOrEmpty(emailField.getText());
            String phone = valueOrEmpty(phoneField.getText());
            String username = valueOrEmpty(usernameField.getText());
            String password = valueOrEmpty(passwordField.getText());
            String role = valueOrEmpty(roleField.getText());

            if (name.isEmpty() || username.isEmpty() || password.isEmpty() || role.isEmpty()) {
                AlertUtil.showError("Validation Error", "Name, username, password, and role are required.");
                return;
            }

            Employee existing = findByUsername(dataStore, username);
            if (existing != null && existing != selected) {
                AlertUtil.showError("Validation Error", "Username already exists.");
                return;
            }

            if (selected == null) {
                Employee employee = new Employee(name, email, phone, username, password, role);
                dataStore.getEmployees().add(employee);
                table.getSelectionModel().select(employee);
            } else {
                selected.setFullName(name);
                selected.setEmail(email);
                selected.setPhone(phone);
                selected.setUsername(username);
                selected.setPassword(password);
                selected.setRole(role);
                int index = dataStore.getEmployees().indexOf(selected);
                if (index >= 0) {
                    dataStore.getEmployees().set(index, selected);
                }
                table.refresh();
            }

            dataStore.save();
        });

        deleteButton.setOnAction(event -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.showError("Delete Failed", "Select an employee to delete.");
                return;
            }
            dataStore.getEmployees().remove(selected);
            dataStore.save();
            clearForm();
        });
    }

    private void populateForm(Employee employee) {
        if (employee == null) {
            clearForm();
            return;
        }
        nameField.setText(employee.getFullName());
        emailField.setText(employee.getEmail());
        phoneField.setText(employee.getPhone());
        usernameField.setText(employee.getUsername());
        passwordField.setText(employee.getPassword());
        roleField.setText(employee.getRole());
    }

    private void clearForm() {
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        usernameField.clear();
        passwordField.clear();
        roleField.clear();
    }

    private VBox labeledField(String labelText, TextField field) {
        Label label = new Label(labelText);
        return new VBox(4, label, field);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private Employee findByUsername(DataStore dataStore, String username) {
        for (Employee employee : dataStore.getEmployees()) {
            if (employee.getUsername() != null && employee.getUsername().equals(username)) {
                return employee;
            }
        }
        return null;
    }

    public Parent getRoot() {
        return root;
    }
}
