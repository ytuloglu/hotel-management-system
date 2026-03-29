package com.hotelmanagement.ui;

import com.hotelmanagement.model.Employee;
import com.hotelmanagement.model.Reservation;
import com.hotelmanagement.model.Room;
import com.hotelmanagement.persistence.DataStore;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainView {
    private final BorderPane root;

    public MainView(DataStore dataStore, Employee employee, Runnable onLogout) {
        this.root = new BorderPane();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Label dateTimeLabel = new Label();
        dateTimeLabel.getStyleClass().add("header-time");
        Label capacityLabel = new Label();
        Label guestLabel = new Label();
        Label availabilityLabel = new Label();
        capacityLabel.getStyleClass().add("header-stat");
        guestLabel.getStyleClass().add("header-stat");
        availabilityLabel.getStyleClass().add("header-stat");

        Label userLabel = new Label("Logged in: " + (employee.getFullName() == null ? "" : employee.getFullName()));
        Button logoutButton = new Button("Logout");
        Timeline clock = new Timeline();
        Runnable updateHeader = () -> {
            dateTimeLabel.setText(LocalDateTime.now().format(formatter));
            int totalCapacity = 0;
            for (Room room : dataStore.getRooms()) {
                totalCapacity += room.getCapacity();
            }
            int guests = 0;
            LocalDate today = LocalDate.now();
            for (Reservation reservation : dataStore.getReservations()) {
                if (reservation.covers(today)) {
                    guests++;
                }
            }
            int available = Math.max(0, totalCapacity - guests);
            capacityLabel.setText("Capacity: " + totalCapacity);
            guestLabel.setText("Guests: " + guests);
            availabilityLabel.setText("Availability: " + available + " people");
        };
        updateHeader.run();

        clock.getKeyFrames().add(new KeyFrame(Duration.seconds(1), event -> updateHeader.run()));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();

        dataStore.getRooms().addListener((ListChangeListener<Room>) change -> updateHeader.run());
        dataStore.getReservations().addListener((ListChangeListener<Reservation>) change -> updateHeader.run());

        logoutButton.setOnAction(event -> {
            dataStore.logoutAll();
            clock.stop();
            onLogout.run();
        });

        HBox leftBar = new HBox(16, dateTimeLabel, capacityLabel, guestLabel, availabilityLabel);
        leftBar.setAlignment(Pos.CENTER_LEFT);
        HBox rightBar = new HBox(12, userLabel, logoutButton);
        rightBar.setAlignment(Pos.CENTER_RIGHT);

        BorderPane topBar = new BorderPane();
        topBar.setLeft(leftBar);
        topBar.setRight(rightBar);
        topBar.setPadding(new Insets(10));
        topBar.getStyleClass().add("header-bar");
        root.setTop(topBar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab roomsTab = new Tab("Rooms", new RoomAvailabilityPane(dataStore).getRoot());
        Tab roomAdminTab = new Tab("Room Management", new RoomManagementPane(dataStore).getRoot());
        Tab employeeTab = new Tab("Employee Management", new EmployeeManagementPane(dataStore).getRoot());
        Tab customerTab = new Tab("Customers & Reservations", new CustomerReservationPane(dataStore).getRoot());

        roomsTab.getStyleClass().add("tab-label-rooms");
        roomAdminTab.getStyleClass().add("tab-label-room-admin");
        employeeTab.getStyleClass().add("tab-label-employee");
        customerTab.getStyleClass().add("tab-label-customer");

        tabPane.getTabs().addAll(roomsTab, roomAdminTab, employeeTab, customerTab);
        root.setCenter(tabPane);
    }

    public Parent getRoot() {
        return root;
    }
}
