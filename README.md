# Hospital Management System

A terminal-based Hospital Management System built with Java and Maven. All data is stored in text files without any database dependency.

## Features

### User Roles
- **ADMIN**: Manage doctor schedules with conflict detection, delete doctors when they leave
- **DOCTOR**: View personal schedule and appointments
- **RECEPTIONIST**: Manage patients, appointments, and billing with validation

### Modules
1. **Login System**: Role-based authentication
2. **Patient Management**: Add and view patients
3. **Doctor Schedule**: Manage doctor availability with overlap prevention
4. **Appointment System**: Create and view appointments with conflict checking
5. **Billing Module**: Generate and view bills

### ✅ **Advanced Features**
- **Schedule Conflict Detection**: Prevents overlapping doctor schedules
- **Appointment Validation**: Checks doctor availability and prevents double-booking
- **Date Validation**: Ensures proper date format and prevents past date appointments
- **Time Range Parsing**: Supports various time formats (9AM-5PM, 10:00-14:00)
- **Doctor Account Management**: Automatic login account creation for new doctors
- **Complete Doctor Lifecycle**: Add, manage, and delete doctors with full cleanup

## Project Structure
```
hospital-management/
├── pom.xml
├── src/main/java/
│   ├── model/              # Data models
│   ├── service/            # Business logic
│   ├── storage/            # File operations
│   ├── controller/         # User interface controllers
│   └── Main.java           # Application entry point
├── src/main/resources/
│   └── data/               # Text file storage
└── README.md
```

## Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

## How to Run

1. **Compile the project:**
   ```bash
   mvn compile
   ```

2. **Run the application:**
   ```bash
   mvn exec:java -Dexec.mainClass="Main"
   ```

   Or alternatively:
   ```bash
   mvn compile exec:java
   ```

## Default Users

The system comes with pre-configured users:

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| doctor1 | doc123 | DOCTOR |
| receptionist1 | rec123 | RECEPTIONIST |

## Usage Guide

### Admin Functions
- Add new doctors with automatic account creation (username/password)
- Add doctor schedules with availability days and times
- View all doctor schedules with consolidated display
- Delete doctors when they leave the hospital (includes cleanup of schedules, appointments, and accounts)

### Receptionist Functions
- Add new patients to the system
- View all registered patients
- View doctor schedules
- Create appointments for patients
- Generate bills for patients
- View bill details

### Doctor Functions
- View personal schedule
- View assigned appointments with patient details

## Data Storage

All data is stored in text files located in `src/main/resources/data/`:

- `users.txt` - User credentials and roles
- `patients.txt` - Patient information
- `doctor_schedule.txt` - Doctor availability
- `appointments.txt` - Appointment records
- `bills.txt` - Billing information

## File Format

Each data file uses comma-separated values (CSV) format:

**users.txt**: `username,password,role`
**patients.txt**: `patientId,name,age,gender,phone`
**doctor_schedule.txt**: `doctorName,availableDays,availableTime`
**appointments.txt**: `appointmentId,patientId,doctorName,date`
**bills.txt**: `billId,patientId,amount`

## Development

To extend the system:

1. Add new model classes in the `model` package
2. Create corresponding service classes in the `service` package
3. Update controllers to handle new functionality
4. Modify the main menu system as needed

## Notes

- No password hashing is implemented (kept simple as requested)
- No time conflict validation for appointments
- No update/delete operations for patients
- All IDs are auto-generated with prefixes (P001, A001, B001, etc.)