package com.hotelmanagement.ui;

import com.hotelmanagement.model.Customer;
import com.hotelmanagement.model.Reservation;
import com.hotelmanagement.model.Room;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.collections.transformation.SortedList;

import java.time.LocalDate;
import java.util.Comparator;

public class CustomerReservationPane {
    private final BorderPane root;
    private final TableView<Customer> customerTable;
    private final TextField customerNameField;
    private final TextField customerEmailField;
    private final TextField customerPhoneField;

    private final TableView<Reservation> reservationTable;
    private final ComboBox<Customer> customerCombo;
    private final ComboBox<Room> roomCombo;
    private final DatePicker checkInPicker;
    private final DatePicker checkOutPicker;

    public CustomerReservationPane(DataStore dataStore) {
        this.root = new BorderPane();
        root.getStyleClass().add("tab-customer");

        SortedList<Customer> sortedCustomers = new SortedList<>(dataStore.getCustomers(), Comparator.naturalOrder());

        customerTable = new TableView<>();
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Customer, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        TableColumn<Customer, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Customer, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        customerTable.getColumns().addAll(nameColumn, emailColumn, phoneColumn);
        customerTable.setItems(sortedCustomers);

        customerNameField = new TextField();
        customerEmailField = new TextField();
        customerPhoneField = new TextField();

        VBox customerForm = new VBox(8,
                labeledField("Full name", customerNameField),
                labeledField("Email", customerEmailField),
                labeledField("Phone", customerPhoneField)
        );
        customerForm.setPadding(new Insets(10));

        Button customerNewButton = new Button("New");
        Button customerSaveButton = new Button("Save");
        Button customerDeleteButton = new Button("Delete");

        HBox customerActions = new HBox(10, customerNewButton, customerSaveButton, customerDeleteButton);
        customerActions.setAlignment(Pos.CENTER_LEFT);
        customerActions.setPadding(new Insets(10));

        VBox customerLeft = new VBox(8,
                new Label("Customer Details"),
                customerForm,
                customerActions
        );
        VBox customerRight = new VBox(8,
                new Label("Customer List"),
                customerTable
        );
        customerLeft.setPrefWidth(320);
        HBox customerSection = new HBox(16, customerLeft, customerRight);
        HBox.setHgrow(customerRight, Priority.ALWAYS);

        reservationTable = new TableView<>();
        reservationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Reservation, String> resCustomerColumn = new TableColumn<>("Customer");
        resCustomerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                customerName(dataStore, cell.getValue().getCustomerId())));
        TableColumn<Reservation, String> resRoomColumn = new TableColumn<>("Room");
        resRoomColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                roomName(dataStore, cell.getValue().getRoomId())));
        TableColumn<Reservation, String> resCheckInColumn = new TableColumn<>("Check-in");
        resCheckInColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCheckIn())));
        TableColumn<Reservation, String> resCheckOutColumn = new TableColumn<>("Check-out");
        resCheckOutColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCheckOut())));
        reservationTable.getColumns().addAll(resCustomerColumn, resRoomColumn, resCheckInColumn, resCheckOutColumn);
        reservationTable.setItems(dataStore.getReservations());

        customerCombo = new ComboBox<>(sortedCustomers);
        customerCombo.setPromptText("Customer");
        customerCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName());
            }
        });
        customerCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName());
            }
        });

        roomCombo = new ComboBox<>(dataStore.getRooms());
        roomCombo.setPromptText("Room");
        roomCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Room item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        roomCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Room item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        checkInPicker = new DatePicker();
        checkOutPicker = new DatePicker();

        VBox reservationForm = new VBox(8,
                labeledField("Customer", customerCombo),
                labeledField("Room", roomCombo),
                labeledField("Check-in", checkInPicker),
                labeledField("Check-out", checkOutPicker)
        );
        reservationForm.setPadding(new Insets(10));

        Button reservationNewButton = new Button("New");
        Button reservationSaveButton = new Button("Save");
        Button reservationDeleteButton = new Button("Delete");

        HBox reservationActions = new HBox(10, reservationNewButton, reservationSaveButton, reservationDeleteButton);
        reservationActions.setAlignment(Pos.CENTER_LEFT);
        reservationActions.setPadding(new Insets(10));

        VBox reservationLeft = new VBox(8,
                new Label("Reservation Details"),
                reservationForm,
                reservationActions
        );
        VBox reservationRight = new VBox(8,
                new Label("Reservation List"),
                reservationTable
        );
        reservationLeft.setPrefWidth(320);
        HBox reservationSection = new HBox(16, reservationLeft, reservationRight);
        HBox.setHgrow(reservationRight, Priority.ALWAYS);

        VBox content = new VBox(16, customerSection, reservationSection);
        content.setPadding(new Insets(10));
        root.setCenter(content);

        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> populateCustomerForm(newVal));
        reservationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> populateReservationForm(dataStore, newVal));

        customerNewButton.setOnAction(event -> {
            customerTable.getSelectionModel().clearSelection();
            clearCustomerForm();
        });

        customerSaveButton.setOnAction(event -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            String name = valueOrEmpty(customerNameField.getText());
            String email = valueOrEmpty(customerEmailField.getText());
            String phone = valueOrEmpty(customerPhoneField.getText());

            if (name.isEmpty()) {
                AlertUtil.showError("Validation Error", "Customer name is required.");
                return;
            }

            if (selected == null) {
                Customer customer = new Customer(name, email, phone);
                dataStore.getCustomers().add(customer);
                customerTable.getSelectionModel().select(customer);
            } else {
                selected.setFullName(name);
                selected.setEmail(email);
                selected.setPhone(phone);
                int index = dataStore.getCustomers().indexOf(selected);
                if (index >= 0) {
                    dataStore.getCustomers().set(index, selected);
                }
                customerTable.refresh();
            }

            dataStore.save();
        });

        customerDeleteButton.setOnAction(event -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.showError("Delete Failed", "Select a customer to delete.");
                return;
            }
            if (hasReservationsForCustomer(dataStore, selected.getId())) {
                AlertUtil.showError("Delete Failed", "Customer has active reservations.");
                return;
            }
            dataStore.getCustomers().remove(selected);
            dataStore.save();
            clearCustomerForm();
        });

        reservationNewButton.setOnAction(event -> {
            reservationTable.getSelectionModel().clearSelection();
            clearReservationForm();
        });

        reservationSaveButton.setOnAction(event -> {
            Reservation selected = reservationTable.getSelectionModel().getSelectedItem();
            Customer customer = customerCombo.getValue();
            Room room = roomCombo.getValue();
            LocalDate checkIn = checkInPicker.getValue();
            LocalDate checkOut = checkOutPicker.getValue();

            if (customer == null || room == null || checkIn == null || checkOut == null) {
                AlertUtil.showError("Validation Error", "All reservation fields are required.");
                return;
            }
            if (!checkOut.isAfter(checkIn)) {
                AlertUtil.showError("Validation Error", "Check-out must be after check-in.");
                return;
            }
            if (!isRoomAvailable(dataStore, room.getId(), checkIn, checkOut, selected)) {
                AlertUtil.showError("Validation Error", "Room is not available for the selected dates.");
                return;
            }

            if (selected == null) {
                Reservation reservation = new Reservation(customer.getId(), room.getId(), checkIn, checkOut);
                dataStore.getReservations().add(reservation);
                reservationTable.getSelectionModel().select(reservation);
            } else {
                selected.setCustomerId(customer.getId());
                selected.setRoomId(room.getId());
                selected.setCheckIn(checkIn);
                selected.setCheckOut(checkOut);
                int index = dataStore.getReservations().indexOf(selected);
                if (index >= 0) {
                    dataStore.getReservations().set(index, selected);
                }
                reservationTable.refresh();
            }

            dataStore.refreshCustomerCheckIns();
            dataStore.save();
        });

        reservationDeleteButton.setOnAction(event -> {
            Reservation selected = reservationTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.showError("Delete Failed", "Select a reservation to delete.");
                return;
            }
            dataStore.getReservations().remove(selected);
            dataStore.refreshCustomerCheckIns();
            dataStore.save();
            clearReservationForm();
        });
    }

    private void populateCustomerForm(Customer customer) {
        if (customer == null) {
            clearCustomerForm();
            return;
        }
        customerNameField.setText(customer.getFullName());
        customerEmailField.setText(customer.getEmail());
        customerPhoneField.setText(customer.getPhone());
    }

    private void clearCustomerForm() {
        customerNameField.clear();
        customerEmailField.clear();
        customerPhoneField.clear();
    }

    private void populateReservationForm(DataStore dataStore, Reservation reservation) {
        if (reservation == null) {
            clearReservationForm();
            return;
        }
        customerCombo.setValue(dataStore.findCustomerById(reservation.getCustomerId()));
        roomCombo.setValue(dataStore.findRoomById(reservation.getRoomId()));
        checkInPicker.setValue(reservation.getCheckIn());
        checkOutPicker.setValue(reservation.getCheckOut());
    }

    private void clearReservationForm() {
        customerCombo.setValue(null);
        roomCombo.setValue(null);
        checkInPicker.setValue(null);
        checkOutPicker.setValue(null);
    }

    private VBox labeledField(String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        return new VBox(4, label, field);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String customerName(DataStore dataStore, String customerId) {
        Customer customer = dataStore.findCustomerById(customerId);
        return customer == null ? "" : customer.getFullName();
    }

    private String roomName(DataStore dataStore, int roomId) {
        Room room = dataStore.findRoomById(roomId);
        return room == null ? "" : room.getName();
    }

    private boolean isRoomAvailable(DataStore dataStore, int roomId, LocalDate checkIn, LocalDate checkOut, Reservation ignore) {
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation == ignore) {
                continue;
            }
            if (reservation.getRoomId() != roomId) {
                continue;
            }
            if (checkIn.isBefore(reservation.getCheckOut()) && checkOut.isAfter(reservation.getCheckIn())) {
                return false;
            }
        }
        return true;
    }

    private boolean hasReservationsForCustomer(DataStore dataStore, String customerId) {
        if (customerId == null) {
            return false;
        }
        for (Reservation reservation : dataStore.getReservations()) {
            if (customerId.equals(reservation.getCustomerId())) {
                return true;
            }
        }
        return false;
    }

    public Parent getRoot() {
        return root;
    }
}
