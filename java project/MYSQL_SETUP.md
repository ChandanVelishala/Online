# MySQL Workbench Setup Guide

## Step 1: Open MySQL Workbench

1. Launch **MySQL Workbench**
2. Click on your **Local instance** connection (usually `Local instance MySQL80` or similar)
3. Enter your MySQL root password when prompted

## Step 2: Create the Database

In the SQL editor, execute the following command:

```sql
CREATE DATABASE IF NOT EXISTS healthcare_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
```

Click the ⚡ (Execute) button or press `Ctrl+Enter` to run the query.

## Step 3: Select the Database

```sql
USE healthcare_db;
```

## Step 4: Verify Database Creation

```sql
SHOW DATABASES;
```

You should see `healthcare_db` in the list.

## Step 5: Update Application Configuration

The application is already configured to use this database. Check the file:
`src/main/resources/application.properties`

Make sure the MySQL password matches your root password:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE
```

## Step 6: Let Spring Boot Create Tables

The application is configured with `spring.jpa.hibernate.ddl-auto=update`, which means:
- **Tables will be automatically created** when you start the application
- You don't need to manually create tables
- The schema will update automatically when entities change

## Step 7: Start the Application

Once the database is created and configured, you can start the application with Maven:

```bash
mvn spring-boot:run
```

Or if Maven is not in PATH, you can run it through your IDE (IntelliJ IDEA, Eclipse, or VS Code).

## Optional: View the Schema After Application Starts

After running the application once, you can view all created tables in MySQL Workbench:

```sql
USE healthcare_db;
SHOW TABLES;
```

You should see tables like:
- `users`
- `doctors`
- `patients`
- `appointments`
- `prescriptions`
- `medicines`
- `lab_tests`
- `bills`

## Optional: Manual Schema Creation (Advanced)

If you prefer to create the schema manually instead of using auto-generation, see the file `database-schema.sql` in the project root.

## Troubleshooting

### Cannot connect to MySQL
- Ensure MySQL service is running
- Check Windows Services → MySQL80 (or your version)
- Verify your password is correct

### Database already exists
- You can drop and recreate: `DROP DATABASE healthcare_db; CREATE DATABASE healthcare_db;`
- Or just use the existing one

### Access denied
- Make sure you're using the correct MySQL root password
- Or create a new MySQL user specifically for this application

## Next Steps

After setting up the database:
1. Start the application
2. Navigate to `http://localhost:8080`
3. Create your first admin account at `/staff/signup`
4. Start using the system!
