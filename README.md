⸻

🏨 Hotel Management System

Object-Oriented Programming Term Project
Java + JavaFX

⸻

📌 Project Overview

This project is a Hotel Management System developed using Java and JavaFX as part of an Object-Oriented Programming term project.

The application demonstrates core OOP principles such as:
	•	Encapsulation
	•	Inheritance
	•	Interfaces
	•	Polymorphism
	•	Separation of concerns

It provides a graphical user interface (GUI) for managing hotel rooms, customers, employees, and reservations, with persistent data storage using a JSON file.

⸻

🎯 Project Objectives

The main goals of this project are:
	•	To design a real-world application using Object-Oriented Programming concepts
	•	To implement a JavaFX-based user interface
	•	To manage hotel operations such as room availability and reservations
	•	To ensure data persistence across application runs
	•	To handle user input validation and error cases gracefully

⸻

✨ Key Features

🔐 Authentication
	•	Login screen with username/password validation
	•	Login logic implemented via a custom ILoginable interface
	•	Default admin account for first-time use
	•	Three real-time analog clocks (London, Tokyo, Istanbul) displayed on the login screen

⸻

🏨 Room Availability Overview
	•	25 rooms displayed in a 5x5 grid
	•	User selects a date range (check-in / check-out)
	•	Rooms are color-coded based on availability:
	•	🟢 Green: fully available
	•	🟠 Orange: partially occupied
	•	🔴 Red: fully occupied
	•	Colors update dynamically when the date range changes
	•	Summary shows available room counts by type

⸻

👤 Room & Guest Interaction
	•	Clicking a room displays reservations overlapping the selected date range
	•	Guest details include name, email, phone, check-in and check-out dates
	•	Actions depend on room state:
	•	Available rooms:
	•	Add a new reservation
	•	Select an existing customer or create a new one
	•	Occupied rooms:
	•	Checkout a guest
	•	Extend stay (update check-out date)
	•	All critical actions require confirmation dialogs

⸻

🗂 Management Screens

Room Management
	•	Add and edit room information
	•	Room attributes include:
	•	Name
	•	Type (Standard, Double, Triple)
	•	Capacity
	•	Price

Employee Management
	•	Add and edit employee records
	•	Employee credentials are used for login authentication

Customer & Reservation Management
	•	Customer list sorted using Comparable<Customer>
	•	First by name
	•	Then by check-in date
	•	Add, edit, and assign reservations
	•	Reservation overlap validation prevents double booking

⸻

📸 Screenshots

1) Login screen  
![Login screen](docs/images/1.png)

2) Rooms tab (availability + actions)  
![Rooms tab](docs/images/2.png)

3) Room management  
![Room management](docs/images/3.png)

4) Employee management  
![Employee management](docs/images/4.png)

5) Customer management  
![Customer management](docs/images/5.png)

⸻

🧠 Object-Oriented Design

Interfaces
	•	ILoginable
	•	Defines login/logout behavior
	•	Implemented by the Employee class
	•	Used directly by the login screen

Inheritance
	•	Person (base class)
	•	Customer
	•	Employee

Encapsulation
	•	All fields are private
	•	Access via getters and setters

Comparable
	•	Customer implements Comparable<Customer>
	•	Sorting rules:
	1.	Customer name
	2.	Check-in date (if names match)

⸻

💾 Data Persistence
	•	All application data is stored in:

data/hotel-data.json


	•	Data is loaded automatically at startup
	•	Changes are saved immediately (auto-save)
	•	Mock data is generated if:
	•	Fewer than 50 customers exist
	•	Fewer than 50 reservations exist in the next 90 days

⸻

⚠️ Validation & Error Handling
	•	Invalid login attempts display error messages
	•	Input validation includes:
	•	Empty fields
	•	Invalid date ranges
	•	Check-out before check-in
	•	Overlapping reservations
	•	All validation errors are shown using user-friendly dialogs

⸻

🛠 Technical Stack
	•	Java 17+
	•	JavaFX 21
	•	Gson 2.10.1 (JSON serialization)
	•	Maven (dependency & build management)

⸻

▶️ How to Run the Application

Option 1: Run with Maven (Recommended)

mvn javafx:run


⸻

Option 2: Run without Maven
	1.	Download:
	•	JavaFX SDK 21
	•	Gson 2.10.1
	2.	Compile and run:

export PATH_TO_FX=/path/to/javafx-sdk-21.0.2/lib
export PATH_TO_GSON=/path/to/gson-2.10.1.jar

mkdir -p out
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls \
     -cp "$PATH_TO_GSON" \
     -d out $(find src/main/java -name "*.java")

java --module-path "$PATH_TO_FX" --add-modules javafx.controls \
     -cp "out:src/main/resources:$PATH_TO_GSON" \
     com.hotelmanagement.MainApp

On Windows, replace : with ; in the classpath.

⸻

🔑 Default Login Credentials
	•	Username: admin
	•	Password: admin

⸻

📁 Project Structure

src/main/java/com/hotelmanagement
 ├─ model         → Core domain classes
 ├─ ui            → JavaFX UI components
 ├─ persistence   → JSON data handling
src/main/resources
 └─ style.css     → UI styling
data
 └─ hotel-data.json
pom.xml           → Maven configuration
README.md         → Project documentation


⸻

📝 Notes
	•	Room availability is calculated dynamically based on date range overlap
	•	All destructive actions require confirmation
	•	The project focuses on correctness, clarity, and maintainability

⸻

✅ Conclusion

This project demonstrates a complete object-oriented desktop application, combining clean architecture, user-friendly design, and persistent data management. It reflects real-world hotel management workflows while adhering to OOP best practices.

⸻
