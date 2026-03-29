package com.hotelmanagement.ui;

import com.hotelmanagement.model.Room;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RoomManagementPane {
    private final BorderPane root;
    private final TableView<Room> table;
    private final TextField idField;
    private final TextField nameField;
    private final TextField typeField;
    private final TextField capacityField;
    private final TextField priceField;
    private final DataStore dataStore;

    public RoomManagementPane(DataStore dataStore) {
        this.dataStore = dataStore;
        this.root = new BorderPane();
        root.getStyleClass().add("tab-room-admin");
        this.table = new TableView<>();

        TableColumn<Room, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Room, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Room, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Room, Integer> capacityColumn = new TableColumn<>("Capacity");
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));

        TableColumn<Room, Double> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        table.getColumns().addAll(idColumn, nameColumn, typeColumn, capacityColumn, priceColumn);
        table.setItems(dataStore.getRooms());

        idField = new TextField();
        nameField = new TextField();
        typeField = new TextField();
        capacityField = new TextField();
        priceField = new TextField();

        VBox form = new VBox(8,
                labeledField("ID", idField),
                labeledField("Name", nameField),
                labeledField("Type", typeField),
                labeledField("Capacity", capacityField),
                labeledField("Price", priceField)
        );
        form.setPadding(new Insets(10));

        Button newButton = new Button("New");
        Button saveButton = new Button("Save");
        Button deleteButton = new Button("Delete");

        HBox actions = new HBox(10, newButton, saveButton, deleteButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(10));

        VBox rightPane = new VBox(10, new Label("Room Details"), form, actions);
        rightPane.setPadding(new Insets(10));

        root.setCenter(table);
        root.setRight(rightPane);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> populateForm(newVal));

        newButton.setOnAction(event -> {
            table.getSelectionModel().clearSelection();
            clearForm();
        });

        saveButton.setOnAction(event -> {
            Room selected = table.getSelectionModel().getSelectedItem();
            Integer id = parseInt(idField.getText(), "ID");
            if (id == null) {
                return;
            }
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            String type = typeField.getText() == null ? "" : typeField.getText().trim();
            Integer capacity = parseInt(capacityField.getText(), "Capacity");
            Double price = parseDouble(priceField.getText(), "Price");
            if (name.isEmpty() || type.isEmpty() || capacity == null || price == null) {
                AlertUtil.showError("Validation Error", "All fields are required.");
                return;
            }

            Room existing = dataStore.findRoomById(id);
            if (existing != null && existing != selected) {
                AlertUtil.showError("Validation Error", "Room ID already exists.");
                return;
            }

            if (selected == null) {
                Room room = new Room(id, name, type, capacity, price);
                dataStore.getRooms().add(room);
                table.getSelectionModel().select(room);
            } else {
                selected.setId(id);
                selected.setName(name);
                selected.setType(type);
                selected.setCapacity(capacity);
                selected.setPrice(price);
                int index = dataStore.getRooms().indexOf(selected);
                if (index >= 0) {
                    dataStore.getRooms().set(index, selected);
                }
                table.refresh();
            }

            dataStore.save();
        });

        deleteButton.setOnAction(event -> {
            Room selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.showError("Delete Failed", "Select a room to delete.");
                return;
            }
            if (hasReservationsForRoom(selected.getId())) {
                AlertUtil.showError("Delete Failed", "Room has active reservations.");
                return;
            }
            dataStore.getRooms().remove(selected);
            dataStore.save();
            clearForm();
        });
    }

    private void populateForm(Room room) {
        if (room == null) {
            clearForm();
            return;
        }
        idField.setText(String.valueOf(room.getId()));
        nameField.setText(room.getName());
        typeField.setText(room.getType());
        capacityField.setText(String.valueOf(room.getCapacity()));
        priceField.setText(String.valueOf(room.getPrice()));
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        typeField.clear();
        capacityField.clear();
        priceField.clear();
    }

    private VBox labeledField(String labelText, TextField field) {
        Label label = new Label(labelText);
        VBox box = new VBox(4, label, field);
        return box;
    }

    private Integer parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException ex) {
            AlertUtil.showError("Validation Error", fieldName + " must be a number.");
            return null;
        }
    }

    private Double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value == null ? "" : value.trim());
        } catch (NumberFormatException ex) {
            AlertUtil.showError("Validation Error", fieldName + " must be a number.");
            return null;
        }
    }

    private boolean hasReservationsForRoom(int roomId) {
        return dataStore.getReservations().stream().anyMatch(reservation -> reservation.getRoomId() == roomId);
    }

    public Parent getRoot() {
        return root;
    }
}
