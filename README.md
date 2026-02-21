# Online Medication & Prescription Tracker

A comprehensive full-stack Java healthcare management system with role-based authentication and feature-rich dashboards.

## 🌟 Features

### Separate Authentication Portals
- **Staff Portal**: For Administrators, Doctors, and Lab Staff
- **Patient Portal**: Completely separate login system for patients

### Role-Based Dashboards

#### 🔧 Admin Dashboard
- Manage doctors (Add, Edit, Delete)
- View all appointments
- Assign doctors to appointments
- Generate appointment bills in PDF format

#### 👨‍⚕️ Doctor Dashboard
- View assigned appointments
- Add prescriptions with medications
- Request lab tests for patients
- Mark appointments as completed

#### 🔬 Lab Staff Dashboard
- View lab test requests from doctors
- Upload test results
- Generate lab bills in PDF format
- Track test status

#### 👤 Patient Dashboard
- Book new appointments
- View appointment history
- View prescriptions and medications
- View lab test results
- Download and print all bills (Appointment + Lab)

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Security**: Spring Security with JWT authentication
- **Database**: H2 (embedded) - easily switchable to MySQL/PostgreSQL
- **ORM**: Spring Data JPA
- **PDF Generation**: iText 8.0.2
- **Build Tool**: Maven

### Frontend
- **HTML5** with modern semantic markup
- **CSS3** with glassmorphism effects and gradients
- **Vanilla JavaScript** for dynamic interactions
- **Font**: Google Fonts (Inter)

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Installation & Running

1. **Build the project**:
   ```bash
   mvn clean install
   ```

2. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**:
   - Open your browser and navigate to: `http://localhost:8080`

### H2 Database Console (Development)
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:healthcaredb`
- Username: `sa`
- Password: (leave empty)

## 📁 Project Structure

```
healthcare-management/
├── src/
│   ├── main/
│   │   ├── java/com/healthcare/
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── model/            # JPA Entities
│   │   │   ├── repository/       # JPA Repositories
│   │   │   ├── security/         # JWT & Security Config
│   │   │   ├── service/          # Business Logic
│   │   │   └── HealthcareManagementApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/          # Stylesheets
│   │       │   ├── js/           # JavaScript files
│   │       │   ├── index.html    # Home page
│   │       │   ├── staff-*.html  # Staff portal pages
│   │       │   ├── patient-*.html # Patient portal pages
│   │       │   └── *-dashboard.html # Dashboards
│   │       └── application.properties
│   └── test/
├── pdfs/                         # Generated bill PDFs
├── results/                      # Lab test result files
└── pom.xml
```

## 🔐 Security Architecture

### Authentication Flow
1. **Separate Endpoints**:
   - Staff: `/api/staff/auth/login` and `/api/staff/auth/signup`
   - Patient: `/api/patient/auth/login` and `/api/patient/auth/signup`

2. **JWT Token-Based Authentication**:
   - Token includes user role and entity ID
   - Tokens stored in browser localStorage
   - Each API request requires `Authorization: Bearer <token>`

3. **Role-Based Access Control**:
   - `ROLE_ADMIN` → `/api/admin/**`
   - `ROLE_DOCTOR` → `/api/doctor/**`
   - `ROLE_LAB_STAFF` → `/api/lab/**`
   - `ROLE_PATIENT` → `/api/patient/**`

## 📡 API Endpoints

### Staff Authentication
- `POST /api/staff/auth/signup` - Register staff member
- `POST /api/staff/auth/login` - Staff login

### Patient Authentication
- `POST /api/patient/auth/signup` - Register patient
- `POST /api/patient/auth/login` - Patient login

### Admin Operations
- `GET /api/admin/doctors` - List all doctors
- `POST /api/admin/doctors` - Add doctor
- `PUT /api/admin/doctors/{id}` - Update doctor
- `DELETE /api/admin/doctors/{id}` - Delete doctor
- `GET /api/admin/appointments` - List all appointments
- `POST /api/admin/appointments/{id}/assign` - Assign doctor to appointment
- `POST /api/admin/appointments/{id}/bill` - Generate appointment bill

### Doctor Operations
- `GET /api/doctor/appointments` - Get my appointments
- `POST /api/doctor/prescriptions` - Add prescription
- `POST /api/doctor/lab-tests` - Request lab test
- `PUT /api/doctor/appointments/{id}/complete` - Mark appointment complete

### Lab Operations
- `GET /api/lab/tests` - Get all lab tests
- `GET /api/lab/tests/pending` - Get pending tests
- `PUT /api/lab/tests/{id}/results` - Upload test results
- `POST /api/lab/tests/{id}/bill` - Generate lab bill

### Patient Operations
- `GET /api/patient/profile` - Get patient profile
- `GET /api/patient/doctors` - List available doctors
- `POST /api/patient/appointments` - Book appointment
- `GET /api/patient/appointments` - Get my appointments
- `GET /api/patient/prescriptions` - Get my prescriptions
- `GET /api/patient/medications` - Get all my medications
- `GET /api/patient/lab-tests` - Get my lab tests
- `GET /api/patient/bills` - Get all my bills
- `GET /api/patient/bills/{id}/pdf` - Download bill PDF

## 🎨 UI Features

### Modern Design
- **Glassmorphism effects** with backdrop blur
- **Vibrant gradients** for buttons and headings
- **Smooth animations** and transitions
- **Dark theme** with accent colors
- **Responsive design** for all screen sizes

### User Experience
- Real-time form validation
- Loading spinners for async operations
- Success/error alerts with auto-dismiss
- Modal dialogs for data entry
- Tabbed interfaces for organized data
- PDF download with one click

## 📊 Database Schema

### Core Entities
- **User** - Base authentication entity
- **Patient** - Patient profile and details
- **Doctor** - Doctor profile and specialization
- **Admin** - Administrator details
- **LabStaff** - Lab staff details
- **Appointment** - Appointment bookings
- **Prescription** - Medical prescriptions
- **Medication** - Prescription medications
- **LabTest** - Lab test requests and results
- **Bill** - Billing records (Appointment & Lab)

## 🔄 Workflows

### Patient Workflow
1. Register/Login → Patient Portal
2. Book appointment with preferred doctor
3. Wait for admin to assign/confirm
4. Attend appointment
5. Receive prescription from doctor
6. Get lab test requests (if needed)
7. View lab results when ready
8. Download all bills (appointment + lab)

### Admin Workflow
1. Login → Admin Dashboard
2. Manage doctor roster
3. View pending appointments
4. Assign doctors to appointments
5. Generate appointment bills
6. Bills automatically sent to patient

### Doctor Workflow
1. Login → Doctor Dashboard
2. View assigned appointments
3. Add prescriptions with medications
4. Request lab tests for patients
5. Mark appointments as completed

### Lab Staff Workflow
1. Login → Lab Dashboard
2. View test requests from doctors
3. Process tests and upload results
4. Generate lab bills
5. Bills automatically sent to patient

## 🔧 Configuration

### Switching to MySQL/PostgreSQL

Update `application.properties`:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/healthcare
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update

# PostgreSQL Configuration
# spring.datasource.url=jdbc:postgresql://localhost:5432/healthcare
# spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Add dependency to `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>
```

## 📝 Default Test Accounts

After first run, create accounts via signup pages:

### Admin
- Use staff signup with role "Administrator"

### Doctor
- Use staff signup with role "Doctor"
- Provide specialization

### Lab Staff
- Use staff signup with role "Lab Staff"

### Patient
- Use patient signup (completely separate)

## 🔒 Security Notes

1. **JWT Secret**: Change `app.jwt.secret` in production
2. **Password Encoding**: BCrypt with default strength
3. **Token Expiration**: 24 hours (configurable)
4. **CORS**: Currently allows all origins (restrict in production)

## 📱 Browser Compatibility

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## 🤝 Contributing

This is a demonstration project. For production use:
1. Add comprehensive error handling
2. Implement password reset functionality
3. Add email notifications
4. Implement audit logging
5. Add unit and integration tests
6. Set up CI/CD pipeline
7. Configure HTTPS
8. Implement rate limiting

## 📄 License

This project is created for educational purposes.

## 👨‍💻 Author

Healthcare Management System - Full Stack Java Application

---

**Built with ❤️ using Spring Boot and Modern Web Technologies**
