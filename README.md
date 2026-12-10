# SmartPark – Smart Parking Management System

A console-based Smart Parking Management System developed using Java, demonstrating Object-Oriented Programming (OOP) concepts.

## Overview

SmartPark allows customers to register, manage their vehicles, view available parking slots, book parking spaces, make demo payments, and submit feedback. An admin module provides access to customer, vehicle, booking, payment, and feedback records.

## Features

### Customer Module
- Customer registration and login
- Add and view registered vehicles
- View parking slots
- Book parking slots for a selected duration
- View booking details
- Process simulated payments
- Submit feedback and ratings

### Admin Module
- Admin login
- View registered customers
- View vehicles and parking slots
- View bookings and payment records
- View customer feedback
- Generate a basic system report

## OOP Concepts Used

| Concept | Implementation |
|---|---|
| Encapsulation | Private fields and getters in the User class |
| Inheritance | Customer and Admin extend User |
| Abstraction | Abstract User and Payment classes |
| Polymorphism | DemoPayment overrides the process() method |

## Technologies Used

- Java
- Java Collections Framework
- Java Date and Time API
- UUID for generating unique booking and payment references

## Project Structure

```text
SmartPark-OOP/
├── SmartPark.java
├── README.md
└── .gitignore
```

## Requirements

- JDK 17 or later
- Java compiler (javac)

## How to Run

1. Clone this repository:

```bash
git clone YOUR_REPOSITORY_URL
```

2. Navigate into the project directory:

```bash
cd SmartPark-OOP
```

3. Compile the Java program:

```bash
javac SmartPark.java
```

4. Run the application:

```bash
java SmartPark
```

## Demo Login Credentials

| Role | Username | Password |
|---|---|---|
| Customer | customer | park123 |
| Admin | admin | admin123 |

## Notes and Limitations

- This is a console-based Java application.
- Application data is stored in memory and resets when the program exits.
- Payment processing is simulated and does not involve a real payment gateway.
- The project does not currently use a database.

## Future Improvements

- Database integration for persistent storage
- Graphical user interface
- Real payment gateway integration
- Enhanced booking and parking management features

---

Developed as an Object-Oriented Programming project using Java.