# Healthcare Management System - Quick Start Guide

## 🚀 Quick Start (For Windows)

### Option 1: Using the Batch Scripts (Recommended)

1. **Build the project**:
   ```
   Double-click build.bat
   ```

2. **Run the application**:
   ```
   Double-click run.bat
   ```

3. **Access the application**:
   - Open your browser
   - Go to: `http://localhost:8080`

### Option 2: Manual Commands

If you have Maven installed:

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run
```

If Maven is not installed, install it from: https://maven.apache.org/download.cgi

## 📋 System Requirements

- **Java**: Version 17 or higher
- **Maven**: Version 3.6 or higher (optional if using Maven Wrapper)
- **Browser**: Chrome, Firefox, Safari, or Edge (latest versions)

## 🔍 Verifying Installation

### Check Java:
```bash
java -version
```
Should show Java 17 or higher.

### Check Maven:
```bash
mvn -version
```
Should show Maven 3.6 or higher.

## 🎯 First Time Setup

1. **Run the application** (using build.bat and run.bat)

2. **Create test accounts**:
   
   **Admin Account**:
   - Go to Staff Login → Sign Up
   - Choose role: Administrator
   - Fill in details and create account

   **Doctor Account**:
   - Go to Staff Login → Sign Up
   - Choose role: Doctor
   - Add specialization (e.g., Cardiology)
   - Fill in details and create account

   **Lab Staff Account**:
   - Go to Staff Login → Sign Up
   - Choose role: Lab Staff
   - Fill in details and create account

   **Patient Account**:
   - Go to Patient Login → Sign Up
   - Fill in personal details
   - Create account

## 🌐 Accessing Different Portals

- **Home Page**: http://localhost:8080
- **Staff Portal**: http://localhost:8080/staff-login.html
- **Patient Portal**: http://localhost:8080/patient-login.html
- **H2 Database Console**: http://localhost:8080/h2-console

## 📊 Testing the System

### Complete Workflow Test:

1. **As Patient**:
   - Login to patient portal
   - Book an appointment with a doctor
   - You'll see status as "PENDING"

2. **As Admin**:
   - Login to admin dashboard
   - Go to Appointments tab
   - Assign a doctor to the pending appointment
   - Generate a bill for the appointment

3. **As Doctor**:
   - Login to doctor dashboard
   - View the assigned appointment
   - Add a prescription with medications
   - Request a lab test for the patient

4. **As Lab Staff**:
   - Login to lab dashboard
   - View the lab test request
   - Upload test results
   - Generate a lab bill

5. **Back to Patient**:
   - Login to patient portal
   - View your appointment (now CONFIRMED)
   - View prescription and medications
   - View lab test results
   - Download both bills in PDF format

## ⚠️ Troubleshooting

### Maven Not Found
- **Solution**: Download and install Maven from https://maven.apache.org/download.cgi
- Add Maven to your system PATH
- Restart your terminal/command prompt

### Java Not Found
- **Solution**: Download and install Java 17+ from https://adoptium.net/
- Set JAVA_HOME environment variable
- Add Java to your system PATH

### Port 8080 Already in Use
- **Solution**: Stop any application using port 8080
- Or change the port in `src/main/resources/application.properties`:
  ```
  server.port=8081
  ```

### Cannot Access H2 Console
- Make sure the application is running
- Use these credentials:
  - JDBC URL: `jdbc:h2:mem:healthcaredb`
  - Username: `sa`
  - Password: (leave blank)

### PDF Generation Errors
- The application will create a `pdfs` folder automatically
- Ensure the application has write permissions

### Database Connection Issues
- H2 database runs in-memory
- Data is lost when application stops
- For persistent data, switch to MySQL/PostgreSQL (see README.md)

## 📝 Notes

- **Development Mode**: The application runs with H2 in-memory database
- **Data Persistence**: Data is cleared when the application stops
- **Default Port**: 8080
- **Security**: JWT tokens expire after 24 hours

## 🔗 Useful URLs

| Service | URL |
|---------|-----|
| Home Page | http://localhost:8080 |
| Staff Login | http://localhost:8080/staff-login.html |
| Patient Login | http://localhost:8080/patient-login.html |
| H2 Console | http://localhost:8080/h2-console |
| API Base | http://localhost:8080/api |

## 💡 Tips

1. **Testing**: Create multiple accounts for each role to test the full workflow
2. **API Testing**: Use tools like Postman to test the REST APIs
3. **Database**: Check H2 console to see database tables and data
4. **Logs**: Check the console output for debugging information
5. **PDF Files**: Generated PDFs are stored in `./pdfs` directory

## 📞 Need Help?

- Check the main [README.md](README.md) for detailed documentation
- Review the architecture diagram in the artifacts folder
- Verify Java and Maven versions
- Ensure port 8080 is available

---

**Ready to get started? Run `build.bat` followed by `run.bat`!** 🚀
