# Bajaj Finserv Health Qualifier - Spring Boot Application

## Overview
This Spring Boot application automatically executes on startup to solve a SQL problem and submit the solution to a webhook using JWT authentication.

## Project Structure
```
bajaj-qualifier/
├── mock_server.py                          # Python Flask mock server
├── pom.xml                                 # Maven configuration
├── src/main/
│   ├── java/com/bajaj/qualifier/
│   │   ├── BajajQualifierApplication.java  # Main application
│   │   ├── config/
│   │   │   └── AppConfig.java              # RestTemplate configuration
│   │   ├── dto/
│   │   │   ├── WebhookRequest.java         # Webhook generation request DTO
│   │   │   ├── WebhookResponse.java        # Webhook generation response DTO
│   │   │   └── SolutionSubmission.java     # Solution submission DTO
│   │   ├── service/
│   │   │   └── WebhookService.java         # Business logic service
│   │   └── runner/
│   │       └── StartupRunner.java          # Startup execution runner
│   └── resources/
│       └── application.properties          # Application configuration
└── README.md
```

## SQL Problem Solution

**Problem:** Find the highest salary credited to an employee (excluding payments on the 1st day of any month), along with employee name, age, and department.

**Solution:**
```sql
SELECT 
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
    d.DEPARTMENT_NAME
FROM PAYMENTS p
JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE DAY(p.PAYMENT_TIME) != 1
ORDER BY p.AMOUNT DESC
LIMIT 1
```

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- Python 3.7+ (for mock server)
- Flask (Python package)

## Setup Instructions

### 1. Configure Student Information
Edit `src/main/resources/application.properties` and replace with your actual details:
```properties
student.name=YOUR_ACTUAL_NAME
student.regNo=YOUR_ACTUAL_REG_NO
student.email=YOUR_ACTUAL_EMAIL
```

### 2. Install Python Dependencies
```bash
pip install flask
```

### 3. Build the Spring Boot Application
```bash
# Using Maven wrapper (recommended)
./mvnw clean package

# Or using system Maven
mvn clean package
```

## Running the Application

### Step 1: Start the Mock Server
Open a terminal and run:
```bash
python mock_server.py
```

The mock server will start on `http://localhost:5000` with endpoints:
- `POST /hiring/generateWebhook/JAVA` - Generate webhook and token
- `POST /hiring/testWebhook/JAVA` - Receive and validate solution

### Step 2: Run the Spring Boot Application
Open another terminal and run:
```bash
# Using the built JAR
java -jar target/qualifier-1.0.0.jar

# Or using Maven
./mvnw spring-boot:run
```

## Application Flow

1. **Startup Trigger**: `StartupRunner` executes automatically when the application starts
2. **Generate Webhook**: Sends POST request to `/hiring/generateWebhook/JAVA` with student details
3. **Receive Credentials**: Gets webhook URL and JWT access token
4. **Prepare Solution**: Constructs the SQL query solution
5. **Submit Solution**: Sends POST request to webhook URL with JWT token in Authorization header
6. **Retry Logic**: Automatically retries up to 4 times with exponential backoff if submission fails

## Configuration Options

Edit `application.properties` to customize:

```properties
# API Base URL (change when using actual Bajaj server)
api.base.url=http://localhost:5000

# Retry Configuration
api.retry.max-attempts=4
api.retry.initial-delay=1000
api.retry.multiplier=2
```

## Expected Output

### Mock Server Console:
```
Starting Mock Server on http://localhost:5000
Received webhook generation request: {'name': 'John Doe', 'regNo': '21BCE1234', 'email': 'john.doe@example.com'}
================================================================================
RECEIVED SQL QUERY:
SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1
================================================================================
```

### Spring Boot Console:
```
================================================================================
Application started - Executing Bajaj Qualifier workflow
================================================================================
Starting Bajaj Qualifier workflow...
Sending webhook generation request to: http://localhost:5000/hiring/generateWebhook/JAVA
Webhook generated successfully
SQL Solution prepared
Submission attempt 1/4
Submitting solution to: http://localhost:5000/hiring/testWebhook/JAVA
Submission successful
Solution submitted successfully on attempt 1
Workflow completed successfully!
================================================================================
Workflow execution completed
================================================================================
```

## Switching to Actual Bajaj Server

When the actual server is available, update `application.properties`:
```properties
api.base.url=https://actual-bajaj-server-url.com
```

## Troubleshooting

### Mock Server Not Starting
- Ensure Flask is installed: `pip install flask`
- Check if port 5000 is available
- Try running on a different port and update `application.properties`

### Connection Refused Error
- Ensure mock server is running before starting Spring Boot app
- Verify the base URL in `application.properties`

### JWT Token Issues
- The mock server uses a fixed token for testing
- Ensure the Authorization header is sent exactly as received

## Features

✅ Automatic execution on startup (no REST controller needed)  
✅ JWT authentication handling  
✅ Retry logic with exponential backoff  
✅ Comprehensive logging  
✅ Configurable via properties file  
✅ Clean separation of concerns  
✅ Production-ready error handling  

## Author
Replace with your details in `application.properties` before running.
