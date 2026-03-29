package com.hotelmanagement.ui;

import com.hotelmanagement.model.Customer;
import com.hotelmanagement.model.Reservation;
import com.hotelmanagement.model.Room;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RoomAvailabilityPane {
    private final BorderPane root;
    private final DataStore dataStore;
    private final DatePicker startDatePicker;
    private final DatePicker endDatePicker;
    private final Label dateErrorLabel;
    private final GridPane roomGrid;
    private final Map<Integer, StackPane> roomTiles;
    private final Map<Integer, Label> roomLabels;
    private final Label availabilitySummaryLabel;
    private final Label selectedRoomLabel;
    private final Label statusLabel;
    private final Label statusIcon;
    private final ComboBox<Customer> reservationCustomerCombo;
    private final Button addCustomerButton;
    private final DatePicker reservationCheckInPicker;
    private final DatePicker reservationCheckOutPicker;
    private final Button addReservationButton;
    private final VBox addReservationBox;
    private final DatePicker extendCheckoutPicker;
    private final Button extendButton;
    private final Button checkoutButton;
    private final VBox occupiedActionBox;
    private final TableView<ReservationRow> reservationTable;
    private final TableColumn<ReservationRow, String> customerColumn;
    private final TableColumn<ReservationRow, String> checkInColumn;
    private final TableColumn<ReservationRow, String> checkOutColumn;
    private final VBox guestSection;
    private final Label guestListTitle;
    private final VBox detailsBox;
    private final Label nameValue;
    private final Label emailValue;
    private final Label phoneValue;
    private final Label checkInValue;
    private final Label checkOutValue;

    private LocalDate activeStart;
    private LocalDate activeEnd;
    private Room selectedRoom;

    public RoomAvailabilityPane(DataStore dataStore) {
        this.dataStore = dataStore;
        this.root = new BorderPane();
        root.getStyleClass().add("tab-rooms");
        this.roomTiles = new HashMap<>();
        this.roomLabels = new HashMap<>();

        startDatePicker = new DatePicker(LocalDate.now());
        endDatePicker = new DatePicker(LocalDate.now().plusDays(2));
        dateErrorLabel = new Label();
        dateErrorLabel.getStyleClass().add("error-text");

        Button showAvailabilityButton = new Button("Show availability");
        showAvailabilityButton.getStyleClass().add("primary-button");

        HBox dateBox = new HBox(10,
                new Label("Start"), startDatePicker,
                new Label("End"), endDatePicker,
                showAvailabilityButton,
                dateErrorLabel
        );
        dateBox.setPadding(new Insets(10));
        dateBox.setAlignment(Pos.CENTER_LEFT);

        roomGrid = new GridPane();
        roomGrid.setHgap(10);
        roomGrid.setVgap(10);
        roomGrid.setPadding(new Insets(10));

        availabilitySummaryLabel = new Label("Select dates to see availability.");
        availabilitySummaryLabel.getStyleClass().add("availability-summary");
        availabilitySummaryLabel.setMaxWidth(Double.MAX_VALUE);
        availabilitySummaryLabel.setAlignment(Pos.CENTER_LEFT);

        buildRoomGrid();
        dataStore.getRooms().addListener((ListChangeListener<Room>) change -> buildRoomGrid());
        dataStore.getReservations().addListener((ListChangeListener<Reservation>) change -> updateAll());
        dataStore.getCustomers().addListener((ListChangeListener<Customer>) change -> updateGuestList());

        reservationTable = new TableView<>();
        reservationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        reservationTable.setPrefWidth(360);
        double rowHeight = 28;
        reservationTable.setFixedCellSize(rowHeight);
        reservationTable.setPrefHeight(rowHeight * 4 + 34);
        reservationTable.setMaxHeight(rowHeight * 4 + 34);

        customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCustomerName()));

        checkInColumn = new TableColumn<>("Check-in");
        checkInColumn.setCellValueFactory(cell -> new SimpleStringProperty(valueOrDash(formatDate(cell.getValue().getCheckIn()))));

        checkOutColumn = new TableColumn<>("Check-out");
        checkOutColumn.setCellValueFactory(cell -> new SimpleStringProperty(valueOrDash(formatDate(cell.getValue().getCheckOut()))));

        reservationTable.getColumns().addAll(customerColumn, checkInColumn, checkOutColumn);
        reservationTable.setPlaceholder(new Label("Select a room to see guests for the selected dates."));

        selectedRoomLabel = new Label("Selected room: -");
        selectedRoomLabel.getStyleClass().add("selected-room-title");
        statusLabel = new Label("Select dates and a room.");
        statusLabel.getStyleClass().add("status-text");
        statusIcon = new Label();
        statusIcon.getStyleClass().add("status-icon");
        HBox statusRow = new HBox(6, statusLabel, statusIcon);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        SortedList<Customer> sortedCustomers = new SortedList<>(dataStore.getCustomers(), Comparator.naturalOrder());
        reservationCustomerCombo = new ComboBox<>(sortedCustomers);
        reservationCustomerCombo.setPromptText("Select customer");
        reservationCustomerCombo.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName());
            }
        });
        reservationCustomerCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName());
            }
        });
        reservationCustomerCombo.setMaxWidth(Double.MAX_VALUE);

        addCustomerButton = new Button("Add new customer");
        HBox customerSelectRow = new HBox(8, reservationCustomerCombo, addCustomerButton);
        customerSelectRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(reservationCustomerCombo, Priority.ALWAYS);

        reservationCheckInPicker = new DatePicker();
        reservationCheckOutPicker = new DatePicker();
        reservationCheckInPicker.setPromptText("Check-in");
        reservationCheckOutPicker.setPromptText("Check-out");

        addReservationButton = new Button("Add reservation");
        addReservationButton.getStyleClass().add("primary-button");
        addReservationButton.setMaxWidth(Double.MAX_VALUE);

        Label addReservationTitle = new Label("Add Reservation");
        addReservationTitle.getStyleClass().add("section-title");
        addReservationBox = new VBox(8,
                addReservationTitle,
                labeledField("Customer", customerSelectRow),
                labeledField("Check-in", reservationCheckInPicker),
                labeledField("Check-out", reservationCheckOutPicker),
                addReservationButton
        );
        addReservationBox.setPadding(new Insets(10));

        extendCheckoutPicker = new DatePicker();
        extendCheckoutPicker.setPromptText("New check-out");
        checkoutButton = new Button("Checkout");
        extendButton = new Button("Extend stay");
        checkoutButton.setDisable(true);
        extendButton.setDisable(true);
        HBox guestActionButtons = new HBox(10, checkoutButton, extendButton);
        Label guestActionsTitle = new Label("Guest Actions");
        guestActionsTitle.getStyleClass().add("section-title");
        occupiedActionBox = new VBox(8,
                guestActionsTitle,
                new Label("Select a guest from the list."),
                labeledField("New check-out", extendCheckoutPicker),
                guestActionButtons
        );
        occupiedActionBox.setPadding(new Insets(10));

        nameValue = new Label("-");
        emailValue = new Label("-");
        phoneValue = new Label("-");
        checkInValue = new Label("-");
        checkOutValue = new Label("-");

        Label detailsTitle = new Label("Customer Details");
        detailsTitle.getStyleClass().add("section-title");
        detailsBox = new VBox(6);
        detailsBox.setPadding(new Insets(10));
        detailsBox.getChildren().addAll(
                detailsTitle,
                detailRow("Name", nameValue),
                detailRow("Email", emailValue),
                detailRow("Phone", phoneValue),
                detailRow("Check-in", checkInValue),
                detailRow("Check-out", checkOutValue)
        );

        guestListTitle = new Label("Guests (selected dates)");
        guestListTitle.getStyleClass().add("section-title");
        guestSection = new VBox(8, guestListTitle, reservationTable, detailsBox);
        VBox rightPane = new VBox(10, selectedRoomLabel, statusRow,
                guestSection, addReservationBox, occupiedActionBox);
        rightPane.setPadding(new Insets(10));
        rightPane.setPrefWidth(380);
        rightPane.setMaxWidth(420);

        root.setTop(dateBox);
        VBox gridBox = new VBox(10, roomGrid, availabilitySummaryLabel);
        gridBox.setAlignment(Pos.TOP_LEFT);
        FlowPane contentRow = new FlowPane(Orientation.HORIZONTAL, 20, 20);
        contentRow.setAlignment(Pos.TOP_CENTER);
        contentRow.getChildren().addAll(gridBox, rightPane);
        contentRow.setPadding(new Insets(10));
        ScrollPane scrollPane = new ScrollPane(contentRow);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        root.setCenter(scrollPane);

        showAvailabilityButton.setOnAction(event -> applyDateRange());
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> dateErrorLabel.setText(""));
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> dateErrorLabel.setText(""));

        reservationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateCustomerDetails(newVal.getCustomer(), newVal.getReservation());
            } else {
                clearCustomerDetails();
            }
            updateReservationSelectionActions();
        });

        addCustomerButton.setOnAction(event -> handleAddCustomer());
        addReservationButton.setOnAction(event -> handleAddReservation());
        checkoutButton.setOnAction(event -> handleCheckout());
        extendButton.setOnAction(event -> handleExtend());

        applyDateRange();
    }

    private void buildRoomGrid() {
        roomGrid.getChildren().clear();
        roomTiles.clear();
        roomLabels.clear();

        List<Room> rooms = new ArrayList<>(dataStore.getRooms());
        rooms.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        int col = 0;
        int row = 0;
        for (Room room : rooms) {
            StackPane tile = new StackPane();
            tile.getStyleClass().add("room-tile");
            tile.setPrefSize(110, 80);
            tile.setCursor(Cursor.HAND);
            Label label = new Label(room.getName());
            label.getStyleClass().add("room-label");
            tile.getChildren().add(label);
            tile.setOnMouseClicked(event -> {
                setSelectedRoom(room);
            });
            roomGrid.add(tile, col, row);
            roomTiles.put(room.getId(), tile);
            roomLabels.put(room.getId(), label);
            col++;
            if (col >= 5) {
                col = 0;
                row++;
            }
        }
    }

    private void updateAll() {
        updateRoomColors();
        updateGuestList();
        updateActionState();
        updateAvailabilitySummary();
    }

    private void applyDateRange() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null || end == null) {
            dateErrorLabel.setText("Select start and end dates.");
            availabilitySummaryLabel.setText("Select dates to see availability.");
            return;
        }
        if (end.isBefore(start)) {
            dateErrorLabel.setText("End date must be after start.");
            availabilitySummaryLabel.setText("Select valid dates to see availability.");
            return;
        }
        dateErrorLabel.setText("");
        activeStart = start;
        activeEnd = end;
        applyReservationDateDefaults();
        updateAll();
    }

    private void updateAvailabilitySummary() {
        if (activeStart == null || activeEnd == null || activeEnd.isBefore(activeStart)) {
            availabilitySummaryLabel.setText("Select dates to see availability.");
            return;
        }

        Map<String, Integer> typeCounts = new HashMap<>();
        int totalAvailable = 0;
        for (Room room : dataStore.getRooms()) {
            RoomStatus status = computeRoomStatus(room.getId(), activeStart, activeEnd);
            if (status != RoomStatus.FREE) {
                continue;
            }
            totalAvailable++;
            String type = normalizeRoomType(room.getType());
            typeCounts.merge(type, 1, Integer::sum);
        }

        if (totalAvailable == 0) {
            availabilitySummaryLabel.setText("No rooms available for selected dates.");
            return;
        }

        List<String> orderedTypes = new ArrayList<>();
        orderedTypes.add("Standard");
        orderedTypes.add("Double");
        orderedTypes.add("Triple");
        for (String type : typeCounts.keySet()) {
            boolean already = false;
            for (String preferred : orderedTypes) {
                if (preferred.equalsIgnoreCase(type)) {
                    already = true;
                    break;
                }
            }
            if (!already) {
                orderedTypes.add(type);
            }
        }

        StringBuilder details = new StringBuilder();
        boolean first = true;
        for (String type : orderedTypes) {
            Integer count = findTypeCount(typeCounts, type);
            if (count == null) {
                continue;
            }
            if (!first) {
                details.append(", ");
            }
            details.append(count).append(" ").append(displayRoomType(type));
            first = false;
        }

        availabilitySummaryLabel.setText(totalAvailable + " rooms available: " + details);
    }

    private void updateRoomColors() {
        LocalDate start = activeStart;
        LocalDate end = activeEnd;
        if (start == null || end == null) {
            return;
        }

        for (Room room : dataStore.getRooms()) {
            StackPane tile = roomTiles.get(room.getId());
            if (tile == null) {
                continue;
            }
            Label label = roomLabels.get(room.getId());
            if (label != null) {
                label.setText(room.getName());
            }
            RoomStatus status = computeRoomStatus(room.getId(), start, end);
            tile.getStyleClass().setAll("room-tile", status.getCssClass());
            if (selectedRoom != null && selectedRoom.getId() == room.getId()) {
                tile.getStyleClass().add("room-selected");
            }
        }
    }

    private RoomStatus computeRoomStatus(int roomId, LocalDate start, LocalDate end) {
        List<Reservation> reservations = dataStore.getReservationsForRoom(roomId);
        boolean anyOccupied = false;
        boolean allOccupied = true;

        LocalDate day = start;
        while (!day.isAfter(end)) {
            boolean covered = false;
            for (Reservation reservation : reservations) {
                if (reservation.covers(day)) {
                    covered = true;
                    break;
                }
            }
            if (covered) {
                anyOccupied = true;
            } else {
                allOccupied = false;
            }
            day = day.plusDays(1);
        }

        if (!anyOccupied) {
            return RoomStatus.FREE;
        }
        if (allOccupied) {
            return RoomStatus.FULL;
        }
        return RoomStatus.PARTIAL;
    }

    private void setSelectedRoom(Room room) {
        selectedRoom = room;
        updateGuestList();
        updateActionState();
        updateRoomColors();
    }

    private void updateGuestList() {
        if (selectedRoom == null) {
            reservationTable.setItems(FXCollections.observableArrayList());
            clearCustomerDetails();
            return;
        }

        if (activeStart == null || activeEnd == null || activeEnd.isBefore(activeStart)) {
            reservationTable.setItems(FXCollections.observableArrayList());
            clearCustomerDetails();
            return;
        }

        List<ReservationRow> rows = new ArrayList<>();
        for (Reservation reservation : dataStore.getReservationsForRoom(selectedRoom.getId())) {
            if (!reservation.overlaps(activeStart, activeEnd)) {
                continue;
            }
            Customer customer = dataStore.findCustomerById(reservation.getCustomerId());
            rows.add(new ReservationRow(customer, reservation));
        }

        dataStore.refreshCustomerCheckIns();
        if (reservationTable.getSortOrder().isEmpty()) {
            rows.sort((a, b) -> {
                Customer customerA = a.getCustomer();
                Customer customerB = b.getCustomer();
                if (customerA == null && customerB == null) {
                    return 0;
                }
                if (customerA == null) {
                    return 1;
                }
                if (customerB == null) {
                    return -1;
                }
                int compare = customerA.compareTo(customerB);
                if (compare != 0) {
                    return compare;
                }
                return compareDates(a.getCheckIn(), b.getCheckIn());
            });
        }
        ObservableList<ReservationRow> observable = FXCollections.observableArrayList(rows);
        reservationTable.setItems(observable);
        if (!reservationTable.getSortOrder().isEmpty()) {
            reservationTable.sort();
        }
        clearCustomerDetails();
        updateReservationSelectionActions();
    }

    private void updateCustomerDetails(Customer customer, Reservation reservation) {
        if (customer == null) {
            clearCustomerDetails();
            return;
        }
        nameValue.setText(valueOrDash(customer.getFullName()));
        emailValue.setText(valueOrDash(customer.getEmail()));
        phoneValue.setText(valueOrDash(customer.getPhone()));

        if (reservation == null) {
            checkInValue.setText("-");
            checkOutValue.setText("-");
        } else {
            checkInValue.setText(valueOrDash(formatDate(reservation.getCheckIn())));
            checkOutValue.setText(valueOrDash(formatDate(reservation.getCheckOut())));
        }
    }

    private void updateActionState() {
        statusIcon.getStyleClass().setAll("status-icon");
        statusIcon.setText("");
        if (selectedRoom == null) {
            selectedRoomLabel.setText("Selected room: -");
            statusLabel.getStyleClass().setAll("status-text");
            statusLabel.setText("Select a room to see guests.");
            guestSection.setVisible(false);
            guestSection.setManaged(false);
            addReservationBox.setVisible(false);
            addReservationBox.setManaged(false);
            occupiedActionBox.setVisible(false);
            occupiedActionBox.setManaged(false);
            return;
        }

        selectedRoomLabel.setText("Selected room: " + valueOrDash(selectedRoom.getName()));
        if (activeStart == null || activeEnd == null || activeEnd.isBefore(activeStart)) {
            statusLabel.getStyleClass().setAll("status-text");
            statusLabel.setText("Select dates and click Show availability.");
            guestSection.setVisible(false);
            guestSection.setManaged(false);
            addReservationBox.setVisible(false);
            addReservationBox.setManaged(false);
            occupiedActionBox.setVisible(false);
            occupiedActionBox.setManaged(false);
            return;
        }

        RoomStatus status = computeRoomStatus(selectedRoom.getId(), activeStart, activeEnd);
        if (status == RoomStatus.FREE) {
            statusLabel.getStyleClass().setAll("status-text", "status-available");
            statusLabel.setText("Room is available for selected dates.");
            statusIcon.setText("✓");
            statusIcon.getStyleClass().add("status-icon-available");
            guestSection.setVisible(false);
            guestSection.setManaged(false);
            addReservationBox.setVisible(true);
            addReservationBox.setManaged(true);
            occupiedActionBox.setVisible(false);
            occupiedActionBox.setManaged(false);
        } else if (status == RoomStatus.PARTIAL) {
            statusLabel.getStyleClass().setAll("status-text", "status-unavailable");
            statusLabel.setText("Room is partially occupied for selected dates.");
            statusIcon.setText("✖");
            statusIcon.getStyleClass().add("status-icon-unavailable");
            guestSection.setVisible(true);
            guestSection.setManaged(true);
            addReservationBox.setVisible(false);
            addReservationBox.setManaged(false);
            occupiedActionBox.setVisible(true);
            occupiedActionBox.setManaged(true);
            updateReservationSelectionActions();
        } else {
            statusLabel.getStyleClass().setAll("status-text", "status-unavailable");
            statusLabel.setText("Room is fully occupied for selected dates.");
            statusIcon.setText("✖");
            statusIcon.getStyleClass().add("status-icon-unavailable");
            guestSection.setVisible(true);
            guestSection.setManaged(true);
            addReservationBox.setVisible(false);
            addReservationBox.setManaged(false);
            occupiedActionBox.setVisible(true);
            occupiedActionBox.setManaged(true);
            updateReservationSelectionActions();
        }
    }

    private void handleAddReservation() {
        if (selectedRoom == null) {
            AlertUtil.showError("Reservation Failed", "Select a room first.");
            return;
        }
        LocalDate checkIn = reservationCheckInPicker.getValue();
        LocalDate checkOut = reservationCheckOutPicker.getValue();
        if (checkIn == null || checkOut == null) {
            AlertUtil.showError("Reservation Failed", "Select check-in and check-out dates.");
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            AlertUtil.showError("Reservation Failed", "Check-out must be after check-in.");
            return;
        }
        if (!isRoomAvailable(selectedRoom.getId(), checkIn, checkOut, null)) {
            AlertUtil.showError("Reservation Failed", "Room is not available for the selected dates.");
            return;
        }

        Customer customer = reservationCustomerCombo.getValue();
        if (customer == null) {
            AlertUtil.showError("Reservation Failed", "Select a customer or add a new one.");
            return;
        }

        Reservation reservation = new Reservation(customer.getId(), selectedRoom.getId(), checkIn, checkOut);
        dataStore.getReservations().add(reservation);
        dataStore.refreshCustomerCheckIns();
        dataStore.save();
        clearReservationInputs();
        updateAll();
        AlertUtil.showInfo("Reservation Saved", "Reservation saved.");
    }

    private void handleAddCustomer() {
        Customer customer = promptNewCustomer();
        if (customer == null) {
            return;
        }
        dataStore.getCustomers().add(customer);
        dataStore.save();
        reservationCustomerCombo.getSelectionModel().select(customer);
        AlertUtil.showInfo("Customer Saved", "Customer saved.");
    }

    private void handleCheckout() {
        ReservationRow row = reservationTable.getSelectionModel().getSelectedItem();
        if (row == null || row.getReservation() == null) {
            AlertUtil.showError("Checkout Failed", "Select a guest to checkout.");
            return;
        }
        String guestName = row.getCustomer() == null ? "selected guest" : row.getCustomerName();
        String roomName = selectedRoom == null ? "the room" : valueOrDash(selectedRoom.getName());
        if (!AlertUtil.showConfirm("Confirm Checkout", "Checkout " + guestName + " from " + roomName + "?")) {
            return;
        }
        dataStore.getReservations().remove(row.getReservation());
        dataStore.refreshCustomerCheckIns();
        dataStore.save();
        updateAll();
        AlertUtil.showInfo("Checkout Complete", "Guest checked out.");
    }

    private void handleExtend() {
        ReservationRow row = reservationTable.getSelectionModel().getSelectedItem();
        if (row == null || row.getReservation() == null) {
            AlertUtil.showError("Extend Failed", "Select a guest to extend.");
            return;
        }
        Reservation reservation = row.getReservation();
        LocalDate newCheckout = extendCheckoutPicker.getValue();
        if (newCheckout == null) {
            AlertUtil.showError("Extend Failed", "Select a new check-out date.");
            return;
        }
        if (reservation.getCheckOut() != null && !newCheckout.isAfter(reservation.getCheckOut())) {
            AlertUtil.showError("Extend Failed", "New check-out must be after current check-out.");
            return;
        }
        if (reservation.getCheckIn() != null && !newCheckout.isAfter(reservation.getCheckIn())) {
            AlertUtil.showError("Extend Failed", "New check-out must be after check-in.");
            return;
        }
        if (!isRoomAvailable(reservation.getRoomId(), reservation.getCheckIn(), newCheckout, reservation)) {
            AlertUtil.showError("Extend Failed", "Room is not available for the extended dates.");
            return;
        }
        String guestName = row.getCustomer() == null ? "selected guest" : row.getCustomerName();
        if (!AlertUtil.showConfirm("Confirm Extension", "Extend stay for " + guestName + " until " + newCheckout + "?")) {
            return;
        }
        reservation.setCheckOut(newCheckout);
        int index = dataStore.getReservations().indexOf(reservation);
        if (index >= 0) {
            dataStore.getReservations().set(index, reservation);
        }
        dataStore.refreshCustomerCheckIns();
        dataStore.save();
        updateAll();
        AlertUtil.showInfo("Stay Extended", "Checkout date updated.");
    }

    private void clearReservationInputs() {
        reservationCustomerCombo.setValue(null);
        applyReservationDateDefaults();
    }

    private void updateReservationSelectionActions() {
        ReservationRow row = reservationTable.getSelectionModel().getSelectedItem();
        boolean hasSelection = row != null && row.getReservation() != null;
        checkoutButton.setDisable(!hasSelection);
        extendButton.setDisable(!hasSelection);
        if (hasSelection) {
            extendCheckoutPicker.setValue(row.getReservation().getCheckOut());
        } else {
            extendCheckoutPicker.setValue(null);
        }
    }

    private void applyReservationDateDefaults() {
        if (activeStart == null || activeEnd == null) {
            reservationCheckInPicker.setValue(null);
            reservationCheckOutPicker.setValue(null);
            return;
        }
        reservationCheckInPicker.setValue(activeStart);
        reservationCheckOutPicker.setValue(activeEnd.plusDays(1));
    }

    private boolean isRoomAvailable(int roomId, LocalDate checkIn, LocalDate checkOut, Reservation ignore) {
        if (checkIn == null || checkOut == null) {
            return false;
        }
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation == ignore) {
                continue;
            }
            if (reservation.getRoomId() != roomId) {
                continue;
            }
            if (reservation.getCheckIn() == null || reservation.getCheckOut() == null) {
                continue;
            }
            if (checkIn.isBefore(reservation.getCheckOut()) && checkOut.isAfter(reservation.getCheckIn())) {
                return false;
            }
        }
        return true;
    }

    private Customer promptNewCustomer() {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("New Customer");
        dialog.setHeaderText("Add a new customer");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 20, 10, 20));

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        grid.add(new Label("Full name"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone"), 0, 2);
        grid.add(phoneField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            saveButton.setDisable(valueOrEmpty(newVal).isEmpty());
        });

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                String name = valueOrEmpty(nameField.getText());
                if (name.isEmpty()) {
                    return null;
                }
                return new Customer(name, valueOrEmpty(emailField.getText()), valueOrEmpty(phoneField.getText()));
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        return result.orElse(null);
    }

    private void clearCustomerDetails() {
        nameValue.setText("-");
        emailValue.setText("-");
        phoneValue.setText("-");
        checkInValue.setText("-");
        checkOutValue.setText("-");
    }

    private HBox detailRow(String labelText, Label valueLabel) {
        Label label = new Label(labelText + ":");
        label.getStyleClass().add("detail-label");
        HBox row = new HBox(6, label, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox labeledField(String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        return new VBox(4, label, field);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private int compareDates(LocalDate first, LocalDate second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return 1;
        }
        if (second == null) {
            return -1;
        }
        return first.compareTo(second);
    }

    private String normalizeRoomType(String type) {
        if (type == null || type.isBlank()) {
            return "Standard";
        }
        return type.trim();
    }

    private String displayRoomType(String type) {
        if (type == null || type.isBlank()) {
            return "Standard";
        }
        return type.trim();
    }

    private Integer findTypeCount(Map<String, Integer> typeCounts, String type) {
        for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(type)) {
                return entry.getValue();
            }
        }
        return null;
    }

    public Parent getRoot() {
        return root;
    }

    private static class ReservationRow {
        private final Customer customer;
        private final Reservation reservation;

        ReservationRow(Customer customer, Reservation reservation) {
            this.customer = customer;
            this.reservation = reservation;
        }

        Customer getCustomer() {
            return customer;
        }

        Reservation getReservation() {
            return reservation;
        }

        String getCustomerName() {
            if (customer == null || customer.getFullName() == null || customer.getFullName().isBlank()) {
                return "-";
            }
            return customer.getFullName();
        }

        LocalDate getCheckIn() {
            return reservation == null ? null : reservation.getCheckIn();
        }

        LocalDate getCheckOut() {
            return reservation == null ? null : reservation.getCheckOut();
        }
    }

    private enum RoomStatus {
        FREE("room-free"),
        PARTIAL("room-partial"),
        FULL("room-full");

        private final String cssClass;

        RoomStatus(String cssClass) {
            this.cssClass = cssClass;
        }

        public String getCssClass() {
            return cssClass;
        }
    }
}
