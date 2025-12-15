# Hospital Management System Demo

## Quick Start

1. **Compile and Run:**
   ```bash
   mvn compile exec:java
   ```

2. **Login with Default Users:**
   - **Admin**: username=`admin`, password=`admin123`
   - **Doctor**: username=`doctor1`, password=`doc123`
   - **Receptionist**: username=`receptionist1`, password=`rec123`

## Demo Workflow

### 1. Admin Login (admin/admin123)
- Add new doctors with automatic account creation
- Add doctor schedules with conflict detection
- View all doctor schedules
- Delete doctors (when they leave hospital)

### 2. Receptionist Login (receptionist1/rec123)
- Add patients
- View all patients
- View doctor schedules
- Create appointments
- Generate bills
- View bill details

### 3. Doctor Login (doctor1/doc123)
- View personal schedule
- View assigned appointments

## Sample Test Data

### Add New Doctor (Admin)
```
Doctor Name: Dr. Smith
Password: smith123
Available Days: Mon, Wed, Fri
Available Time: 9AM-5PM
```
*System automatically creates login account: Dr. Smith can now login with username "Dr. Smith" and password "smith123"*

**Try Adding Conflicting Schedule:**
```
Doctor Name: Dr. Smith
Available Days: Mon, Tue
Available Time: 10AM-3PM
```
*Result: System will detect overlap on Monday and prevent addition*

### Add Patient (Receptionist)
```
Name: John Doe
Age: 30
Gender: Male
Phone: 123-456-7890
```

### Create Appointment (Receptionist)
```
Patient ID: P001 (from previous step)
Doctor: Dr. Smith
Date: 16/12/2024 (Monday - within doctor's schedule)
```

**Try Invalid Appointments:**
- Past date: `10/12/2024` → *Rejected*
- Wrong day: `17/12/2024` (Tuesday) → *Rejected (Dr. Smith not available)*
- Duplicate: Same doctor, same date → *Rejected*

### Generate Bill (Receptionist)
```
Patient ID: P001
Amount: 150.00
```

## Data Files Location
All data is stored in `src/main/resources/data/`:
- `users.txt` - User accounts
- `patients.txt` - Patient records
- `doctor_schedule.txt` - Doctor availability
- `appointments.txt` - Appointment bookings
- `bills.txt` - Billing records

## Features Demonstrated
✅ Role-based login system
✅ Patient management
✅ Doctor schedule management with conflict detection
✅ Appointment booking with validation
✅ Billing system
✅ Text file storage (no database)
✅ Menu-driven terminal interface
✅ **NEW**: Schedule overlap prevention
✅ **NEW**: Appointment conflict checking
✅ **NEW**: Date validation and future date enforcement
✅ **NEW**: Doctor availability verification
✅ **NEW**: Doctor deletion with automatic cleanup of schedules and appointments
✅ **NEW**: Automatic doctor account creation when adding new doctors
✅ **NEW**: Complete doctor lifecycle management (create → manage → delete)