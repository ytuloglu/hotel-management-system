package com.hotelmanagement.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hotelmanagement.model.Customer;
import com.hotelmanagement.model.Employee;
import com.hotelmanagement.model.ILoginable;
import com.hotelmanagement.model.Reservation;
import com.hotelmanagement.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class DataStore {
    private static final Path DATA_PATH = Paths.get("data", "hotel-data.json");
    private static final int MOCK_CUSTOMER_TARGET = 50;
    private static final int MOCK_RESERVATION_TARGET = 50;
    private static final int SEED_WINDOW_DAYS = 90;
    private static final int BLOCK_ROOM_TARGET = 8;
    private static final int BLOCK_STAY_DAYS = 7;
    private static final String[] FIRST_NAMES = {
            "Alex", "Jordan", "Taylor", "Sam", "Casey",
            "Morgan", "Chris", "Jamie", "Riley", "Avery",
            "Parker", "Cameron", "Drew", "Quinn", "Reese"
    };
    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Brown", "Miller", "Davis",
            "Wilson", "Moore", "Taylor", "Anderson", "Thomas",
            "Jackson", "White", "Harris", "Martin", "Thompson"
    };

    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private final ObservableList<Employee> employees = FXCollections.observableArrayList();
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final Gson gson;
    private boolean suppressAutoSave;

    public DataStore() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
        installAutoSave();
    }

    public void load() {
        boolean dataFileExists = Files.exists(DATA_PATH);
        suppressAutoSave = true;
        if (dataFileExists) {
            try (Reader reader = Files.newBufferedReader(DATA_PATH)) {
                DataSnapshot snapshot = gson.fromJson(reader, DataSnapshot.class);
                if (snapshot != null) {
                    rooms.setAll(nullSafe(snapshot.rooms));
                    employees.setAll(nullSafe(snapshot.employees));
                    customers.setAll(nullSafe(snapshot.customers));
                    reservations.setAll(nullSafe(snapshot.reservations));
                }
            } catch (IOException e) {
                System.err.println("Failed to read data file: " + e.getMessage());
            }
        }

        ensureDefaults();
        ensureMockData();
        refreshCustomerCheckIns();
        suppressAutoSave = false;
        save();
    }

    public void save() {
        try {
            Files.createDirectories(DATA_PATH.getParent());
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
            return;
        }

        DataSnapshot snapshot = new DataSnapshot();
        snapshot.rooms = new ArrayList<>(rooms);
        snapshot.employees = new ArrayList<>(employees);
        snapshot.customers = new ArrayList<>(customers);
        snapshot.reservations = new ArrayList<>(reservations);

        try (Writer writer = Files.newBufferedWriter(DATA_PATH)) {
            gson.toJson(snapshot, writer);
        } catch (IOException e) {
            System.err.println("Failed to write data file: " + e.getMessage());
        }
    }

    public Optional<Employee> authenticate(String username, String password) {
        for (Employee employee : employees) {
            ILoginable loginable = employee;
            if (loginable.login(username, password)) {
                return Optional.of(employee);
            }
        }
        return Optional.empty();
    }

    public void logoutAll() {
        for (Employee employee : employees) {
            employee.logout();
        }
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public ObservableList<Employee> getEmployees() {
        return employees;
    }

    public ObservableList<Customer> getCustomers() {
        return customers;
    }

    public ObservableList<Reservation> getReservations() {
        return reservations;
    }

    public List<Reservation> getReservationsForRoom(int roomId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getRoomId() == roomId) {
                result.add(reservation);
            }
        }
        result.sort(Comparator.comparing(Reservation::getCheckIn, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    public Customer findCustomerById(String customerId) {
        for (Customer customer : customers) {
            if (customer.getId() != null && customer.getId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    public Room findRoomById(int roomId) {
        for (Room room : rooms) {
            if (room.getId() == roomId) {
                return room;
            }
        }
        return null;
    }

    public void refreshCustomerCheckIns() {
        Map<String, LocalDate> earliestCheckIn = new HashMap<>();
        for (Reservation reservation : reservations) {
            if (reservation.getCustomerId() == null || reservation.getCheckIn() == null) {
                continue;
            }
            earliestCheckIn.merge(
                    reservation.getCustomerId(),
                    reservation.getCheckIn(),
                    (existing, incoming) -> existing.isAfter(incoming) ? incoming : existing
            );
        }
        for (Customer customer : customers) {
            LocalDate date = earliestCheckIn.get(customer.getId());
            customer.setPrimaryCheckIn(date == null ? LocalDate.MAX : date);
        }
    }

    private void installAutoSave() {
        rooms.addListener((ListChangeListener<Room>) change -> handleDataChange(false));
        employees.addListener((ListChangeListener<Employee>) change -> handleDataChange(false));
        customers.addListener((ListChangeListener<Customer>) change -> handleDataChange(true));
        reservations.addListener((ListChangeListener<Reservation>) change -> handleDataChange(true));
    }

    private void handleDataChange(boolean refreshCheckIns) {
        if (suppressAutoSave) {
            return;
        }
        if (refreshCheckIns) {
            refreshCustomerCheckIns();
        }
        save();
    }

    private void ensureDefaults() {
        if (rooms.isEmpty()) {
            for (int i = 1; i <= 25; i++) {
                String type;
                int capacity;
                double price;
                if (i <= 5) {
                    type = "Double";
                    capacity = 2;
                    price = 150;
                } else if (i <= 8) {
                    type = "Triple";
                    capacity = 3;
                    price = 200;
                } else {
                    type = "Standard";
                    capacity = 1;
                    price = 100;
                }
                rooms.add(new Room(i, "Room " + i, type, capacity, price));
            }
        }
        if (employees.isEmpty()) {
            Employee admin = new Employee("Admin User", "admin@hotel.local", "0000000000",
                    "admin", "admin", "Administrator");
            employees.add(admin);
        }
    }

    private void ensureMockData() {
        if (rooms.isEmpty()) {
            return;
        }

        Random random = new Random();
        LocalDate windowStart = LocalDate.now();
        LocalDate windowEnd = windowStart.plusDays(SEED_WINDOW_DAYS);
        int reservationCount = countReservationsInWindow(windowStart, windowEnd);
        int roomsWithReservations = countRoomsWithReservationsInWindow(windowStart, windowEnd);
        boolean needsMockData = customers.size() < MOCK_CUSTOMER_TARGET
                || reservationCount < MOCK_RESERVATION_TARGET
                || roomsWithReservations < Math.min(BLOCK_ROOM_TARGET, rooms.size());
        if (!needsMockData) {
            return;
        }

        List<Customer> newCustomers = new ArrayList<>();
        int missingCustomers = Math.max(0, MOCK_CUSTOMER_TARGET - customers.size());
        int startIndex = customers.size();
        for (int i = 0; i < missingCustomers; i++) {
            Customer customer = createRandomCustomer(random, startIndex + i + 1);
            customers.add(customer);
            newCustomers.add(customer);
        }

        if (customers.isEmpty()) {
            Customer customer = createRandomCustomer(random, 1);
            customers.add(customer);
            newCustomers.add(customer);
        }

        reservationCount += ensureRoomCoverage(random, windowStart, windowEnd);

        for (Customer customer : newCustomers) {
            Reservation reservation = createRandomReservation(customer, windowStart, windowEnd, 5, random);
            if (reservation != null) {
                reservations.add(reservation);
                reservationCount++;
            }
        }

        int targetReservations = Math.max(MOCK_RESERVATION_TARGET, MOCK_CUSTOMER_TARGET);
        int attempts = 0;
        int maxAttempts = targetReservations * 4;
        while (reservationCount < targetReservations && attempts < maxAttempts) {
            Customer customer = customers.get(random.nextInt(customers.size()));
            Reservation reservation = createRandomReservation(customer, windowStart, windowEnd, 5, random);
            if (reservation != null) {
                reservations.add(reservation);
                reservationCount++;
            }
            attempts++;
        }
    }

    private Customer createRandomCustomer(Random random, int sequence) {
        String first = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
        String last = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
        String fullName = first + " " + last;
        String email = (first + "." + last + sequence + "@example.com").toLowerCase();
        String phone = randomPhone(random);
        return new Customer(fullName, email, phone);
    }

    private int ensureRoomCoverage(Random random, LocalDate windowStart, LocalDate windowEnd) {
        int roomsToSeed = Math.min(BLOCK_ROOM_TARGET, rooms.size());
        int seeded = 0;
        for (Room room : rooms) {
            if (seeded >= roomsToSeed) {
                break;
            }
            if (roomHasReservationInWindow(room.getId(), windowStart, windowEnd)) {
                continue;
            }
            Customer customer = customers.get(random.nextInt(customers.size()));
            Reservation reservation = createBlockReservation(customer, room.getId(), windowStart, windowEnd, BLOCK_STAY_DAYS);
            if (reservation != null) {
                reservations.add(reservation);
                seeded++;
            }
        }
        return seeded;
    }

    private Reservation createRandomReservation(Customer customer, LocalDate windowStart, LocalDate windowEnd, int maxStay, Random random) {
        if (customer == null || rooms.isEmpty()) {
            return null;
        }
        long windowDays = ChronoUnit.DAYS.between(windowStart, windowEnd);
        int maxOffset = (int) Math.max(0, windowDays - maxStay);
        int attempts = 0;
        int maxAttempts = 200;
        while (attempts < maxAttempts) {
            int offset = maxOffset == 0 ? 0 : random.nextInt(maxOffset + 1);
            int stay = 1 + random.nextInt(maxStay);
            LocalDate checkIn = windowStart.plusDays(offset);
            LocalDate checkOut = checkIn.plusDays(stay);
            Room room = rooms.get(random.nextInt(rooms.size()));
            if (isRoomAvailable(room.getId(), checkIn, checkOut)) {
                return new Reservation(customer.getId(), room.getId(), checkIn, checkOut);
            }
            attempts++;
        }
        return null;
    }

    private Reservation createBlockReservation(Customer customer, int roomId, LocalDate windowStart,
                                               LocalDate windowEnd, int blockDays) {
        if (customer == null || blockDays <= 0) {
            return null;
        }
        LocalDate latestStart = windowEnd.minusDays(blockDays);
        if (latestStart.isBefore(windowStart)) {
            return null;
        }
        LocalDate cursor = windowStart;
        while (!cursor.isAfter(latestStart)) {
            LocalDate checkOut = cursor.plusDays(blockDays);
            if (isRoomAvailable(roomId, cursor, checkOut)) {
                return new Reservation(customer.getId(), roomId, cursor, checkOut);
            }
            cursor = cursor.plusDays(1);
        }
        return null;
    }

    private int countReservationsInWindow(LocalDate windowStart, LocalDate windowEnd) {
        int count = 0;
        for (Reservation reservation : reservations) {
            if (reservationOverlapsWindow(reservation, windowStart, windowEnd)) {
                count++;
            }
        }
        return count;
    }

    private int countRoomsWithReservationsInWindow(LocalDate windowStart, LocalDate windowEnd) {
        int count = 0;
        for (Room room : rooms) {
            if (roomHasReservationInWindow(room.getId(), windowStart, windowEnd)) {
                count++;
            }
        }
        return count;
    }

    private boolean roomHasReservationInWindow(int roomId, LocalDate windowStart, LocalDate windowEnd) {
        for (Reservation reservation : reservations) {
            if (reservation.getRoomId() != roomId) {
                continue;
            }
            if (reservationOverlapsWindow(reservation, windowStart, windowEnd)) {
                return true;
            }
        }
        return false;
    }

    private boolean reservationOverlapsWindow(Reservation reservation, LocalDate windowStart, LocalDate windowEnd) {
        if (reservation == null || reservation.getCheckIn() == null || reservation.getCheckOut() == null) {
            return false;
        }
        return reservation.getCheckIn().isBefore(windowEnd) && reservation.getCheckOut().isAfter(windowStart);
    }

    private boolean isRoomAvailable(int roomId, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation reservation : reservations) {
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

    private String randomPhone(Random random) {
        return "05" + String.format("%08d", random.nextInt(100000000));
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }

    private static class DataSnapshot {
        List<Room> rooms;
        List<Employee> employees;
        List<Customer> customers;
        List<Reservation> reservations;
    }
}
