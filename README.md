# ProcureGov - Tender Management System

**Student:** Relebohile Mopa  
**Student Number:** 2333652  
**Module:** Advanced Java (C7-ADJ-11)  
**Submission Date:** 8th May 2026

## Overview

ProcureGov is a comprehensive web-based Tender Management System developed for the Ministry of Public Works of the Kingdom of Lesotho. The system digitizes the complete tender lifecycle from publication through evaluation to contract award, providing transparency, efficiency, and accountability in government procurement processes.

## System Architecture

The system follows the MVC (Model-View-Controller) architecture pattern:

- **Model:** JavaBeans (User, Tender, Bid, BidScore) and DAO classes for data persistence
- **View:** JSP pages with JSTL tags (no scriptlets)
- **Controller:** Servlets handling HTTP requests and business logic
- **Database:** MySQL with connection pooling via JNDI DataSource

## User Roles & Access Control

### 1. Procurement Officer
- **Responsibilities:** Create and manage tenders, participate in evaluations, award contracts
- **Access:** Full tender lifecycle management, evaluation panel, award functionality

### 2. Evaluation Committee Member  
- **Responsibilities:** Evaluate submitted bids using weighted scoring criteria
- **Access:** Evaluation panel for assigned tenders, bid scoring interface

### 3. Supplier
- **Responsibilities:** Register company, browse tenders, submit bids, track status
- **Access:** Tender browsing, bid submission, award notifications

## Database Setup

### Prerequisites
- MySQL Server 8.0 or higher
- Apache Tomcat 9.x or higher
- Java 11 or higher

### Database Configuration

1. **Create Database:**
   ```sql
   CREATE DATABASE ProcureGov;
   ```

2. **Import Schema:**
   ```bash
   mysql -u root -p ProcureGov < schema.sql
   mysql -u root -p ProcureGov < additional_sample_data.sql
   ```

3. **Database Connection:**
   - Connection configured in `web/META-INF/context.xml`
   - Uses JNDI DataSource with connection pooling
   - Default credentials: root/empty password (update as needed)

## Application Deployment

### Step 1: Configure Database Connection
Edit `web/META-INF/context.xml`:
```xml
<Resource name="jdbc/ProcureGovDB"
          username="root"
          password=""
          url="jdbc:mysql://localhost:3306/ProcureGov"/>
```

### Step 2: Create Upload Directory
```bash
mkdir -p C:/ProcureGov/uploads
```
Ensure the directory has write permissions for Tomcat.

### Step 3: Build and Deploy
Using NetBeans:
1. Open the project in NetBeans
2. Clean and Build the project
3. Deploy to Tomcat server

Or manually:
```bash
# Build WAR file
ant build

# Deploy WAR to Tomcat webapps directory
cp dist/ProcureGOV_Relebohile_Mopa_2333652.war $TOMCAT_HOME/webapps/
```

### Step 4: Start Tomcat
```bash
$TOMCAT_HOME/bin/startup.sh  # Linux/Mac
$TOMCAT_HOME/bin/startup.bat # Windows
```

## How to Run the Application

### Step 1: Database Setup

1. **Create Database:**
   ```sql
   CREATE DATABASE ProcureGov;
   ```

2. **Import Schema and Sample Data:**
   ```bash
   mysql -u root -p ProcureGov < schema.sql
   mysql -u root -p ProcureGov < additional_sample_data.sql
   ```

3. **Verify Database Import:**
   ```sql
   USE ProcureGov;
   SELECT reference_number, title, status FROM tender;
   ```

   **Expected Results:**
   - MPW-2026-0001 (OPEN)
   - MPW-2026-0002 (OPEN) 
   - MPW-2026-0003 (CLOSED)
   - MPW-2026-0004 (CLOSED)
   - MPW-2026-0005 (UNDER_EVALUATION)
   - MPW-2026-0006 (EVALUATED)
   - MPW-2026-0007 (AWARDED)
   - MPW-2026-0008 (DRAFT)

### Step 2: Configure Database Connection

Edit `web/META-INF/context.xml`:
```xml
<Resource name="jdbc/ProcureGovDB"
          username="root"
          password=""
          url="jdbc:mysql://localhost:3306/ProcureGov"/>
```

### Step 3: Create Upload Directory

```bash
mkdir -p C:/ProcureGov/uploads
```

### Step 4: Build and Deploy

Using NetBeans:
1. Open the project in NetBeans
2. Clean and Build the project
3. Deploy to Tomcat server

### Step 5: Start Tomcat

```bash
$TOMCAT_HOME/bin/startup.bat  # Windows
$TOMCAT_HOME/bin/startup.sh  # Linux/Mac
```

### Step 6: Access the Application

- **URL:** http://localhost:8080/ProcureGOV_Relebohile_Mopa_2333652/
- **Context Path:** `/ProcureGOV_Relebohile_Mopa_2333652`

## 👤 Predefined User Credentials

### 🏢 Procurement Officers
| Username | Password | Full Name | Email | Role |
|----------|----------|-----------|-------|------|
| mpheko.mokhosi | 123 | Mpheko Mokhosi | mpheko@publicworks.gov.ls | PROCUREMENT_OFFICER |
| lineo.tlali | 123 | Lineo Tlali | lineo@publicworks.gov.ls | PROCUREMENT_OFFICER |
| kabo.molefhe | 123 | Kabo Molefhe | kabo.molefhe@publicworks.gov.bw | PROCUREMENT_OFFICER |
| neo.mogotsi | 123 | Neo Mogotsi | neo.mogotsi@publicworks.gov.bw | PROCUREMENT_OFFICER |

### 📊 Evaluation Committee Members
| Username | Password | Full Name | Email | Role |
|----------|----------|-----------|-------|------|
| thabo.masilo | 123 | Thabo Masilo | thabo@publicworks.gov.ls | EVALUATION_COMMITTEE |
| marethabile.sekoati | 123 | Marethabile Sekoati | marethabile@publicworks.gov.ls | EVALUATION_COMMITTEE |
| tumelo.ramosweu | 123 | Tumelo Ramosweu | tumelo.ramosweu@publicworks.gov.bw | EVALUATION_COMMITTEE |
| lebogang.mokgosi | 123 | Lebogang Mokgosi | lebogang.mokgosi@publicworks.gov.bw | EVALUATION_COMMITTEE |

### 🏭 Suppliers
| Username | Password | Full Name | Company | Email | Role |
|----------|----------|-----------|---------|-------|------|
| khomong_construction | 123 | Khomong Construction (Pty) Ltd | Khomong Construction | info@khomong.co.ls | SUPPLIER |
| maluti_supplies | 123 | Maluti General Supplies | Maluti General Supplies | contact@maluti.co.ls | SUPPLIER |
| lesotho_earthworks | 123 | Lesotho Earthworks (Pty) Ltd | Lesotho Earthworks | tenders@lesothoeathworks.co.ls | SUPPLIER |
| botswana_construction | 123 | Botswana Construction Ltd | Botswana Construction | tenders@botswanaconstructions.co.bw | SUPPLIER |
| gaborone_electrical | 123 | Gaborone Electrical Solutions | Gaborone Electrical | info@gaboroneelectrical.co.bw | SUPPLIER |
| northern_plumbing | 123 | Northern Plumbing Services | Northern Plumbing | contact@northernplumbing.co.bw | SUPPLIER |
| central_supplies | 123 | Central General Supplies | Central General Supplies | orders@centralsupplies.co.bw | SUPPLIER |

### 🔐 Important Security Notes
- **Default Password**: All users have password "123" (SHA-256 hashed)
- **Password Hash**: a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3
- **Testing Purpose**: Change passwords in production environment
- **Account Lockout**: After 3 failed login attempts
- **Session Timeout**: Automatically logs out inactive users
- **Password Reset**: Run `change_passwords.sql` to reset all passwords to "123"

### 🧪 Testing Scenarios

#### **Complete Tender Workflow Test:**
1. **Login as Officer** (`mpheko.mokhosi/123`)
   - Create new tender
   - Set submission deadline
   - Publish tender

2. **Login as Supplier** (`khomong_construction/123`)
   - Browse available tenders
   - Submit bid with documents
   - Track bid status

3. **Login as Evaluator** (`thabo.masilo/123`)
   - Access evaluation dashboard
   - Evaluate submitted bids
   - Submit technical scores

4. **Login as Officer** (`mpheko.mokhosi/123`)
   - View evaluation results
   - Award contract to winning supplier
   - Send award notifications

#### **Officer Evaluation Participation Test:**
1. **Login as Officer** (`mpheko.mokhosi/123`)
2. Click "All Tenders" button
3. Find CLOSED or UNDER_EVALUATION tenders
4. Click "📝 Evaluate" button
5. Participate in bid evaluation process

#### **Secure Logout Test:**
1. Login as any user
2. Navigate through protected pages
3. Click logout
4. Try using browser back button
5. Verify access is denied

**Note:** Passwords are SHA-256 hashed. The default password "password" is for testing only.

## Key Features

### Tender Management
- Automatic reference number generation (MPW-YYYY-NNNN)
- Status workflow enforcement (Draft -> Open -> Closed -> Under Evaluation -> Evaluated -> Awarded)
- File upload for tender notices (PDF, max 5MB)
- Category-based filtering

### Bid Submission
- Server-side deadline enforcement
- One bid per supplier restriction
- Document upload support (PDF/DOCX, max 10MB)
- Real-time status tracking

### Evaluation System
- Weighted scoring calculation:
  - Price Score: 40% (auto-calculated)
  - Technical Compliance: 35% (evaluator input)
  - Delivery Timeline: 25% (auto-calculated)
- Multi-evaluator support with score averaging
- Automatic status transitions

### Security Features
- SHA-256 password hashing
- Session-based authentication
- Role-based access control
- Account lockout after 3 failed attempts
- Session timeout management

## File Structure

```
ProcureGOV_Relebohile_Mopa_2333652/
|-- src/java/com/procuregov/
|   |-- controller/          # Servlets
|   |-- dao/                # Data Access Objects
|   |-- model/               # JavaBeans
|   |-- service/            # Business Logic
|   `-- util/               # Utility Classes
|-- web/
|   |-- WEB-INF/
|   |   |-- web.xml         # Deployment Descriptor
|   |   `-- lib/            # Required JARs
|   |-- META-INF/
|   |   `-- context.xml     # JNDI Configuration
|   |-- css/                # Stylesheets
|   |-- jsp/                # View Pages
|   `-- js/                 # JavaScript Files
|-- schema.sql              # Database Schema
|-- build.xml               # Ant Build Script
`-- README.md               # This File
```

## Required Libraries (JAR files)

Place in `web/WEB-INF/lib/`:
- mysql-connector-java-8.0.33.jar
- jakarta.servlet.jsp.jstl-2.0.0.jar  
- jakarta.servlet.jsp.jstl-api-2.0.0.jar
- jakarta.activation-api-2.0.1.jar
- jakarta.mail-api-2.0.1.jar
- org.eclipse.angus.mail-2.0.2.jar

## Testing the System

### Basic Workflow Test
1. **Login as Officer** -> Create a new tender
2. **Login as Supplier** -> Browse and submit bid
3. **Login as Evaluator** -> Score the bid
4. **Login as Officer** -> Award the contract

### Email Configuration (Optional)
For email notifications, configure SMTP settings in the EmailService class.

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check database name and credentials
   - Ensure MySQL connector JAR is in WEB-INF/lib

2. **File Upload Issues**
   - Verify upload directory exists and has permissions
   - Check file size limits in web.xml

3. **Session/Authentication Issues**
   - Clear browser cookies
   - Check session timeout in web.xml
   - Verify database user records

### Logs and Debugging
- Tomcat logs: `$TOMCAT_HOME/logs/catalina.out`
- Application logs use Java Util Logging
- Check for SQLException details in logs

## Project Requirements Compliance

This implementation satisfies all assessment requirements:

- **Module 1:** User registration & authentication with SHA-256 hashing
- **Module 2:** Tender management with reference number generation
- **Module 3:** Supplier bid submission with deadline enforcement  
- **Module 4:** Bid evaluation with weighted scoring calculations
- **Module 5:** Complete DAO pattern with connection pooling
- **Module 6:** Email notifications for award notices

## Technical Specifications

- **Java Version:** 11+
- **Servlet API:** 4.0
- **JSP:** 2.3 with JSTL (no scriptlets)
- **Database:** MySQL 8.0+
- **Application Server:** Apache Tomcat 9+
- **Build Tool:** Apache Ant
- **Architecture:** MVC Pattern

## Support

For technical issues or questions about the implementation:
- Review the database schema in `schema.sql`
- Check Tomcat logs for error details
- Verify all configuration files are properly set up
- Ensure all required JAR files are present

---

**Academic Integrity Notice:** This implementation represents original work developed for academic assessment purposes. All code, database design, and documentation are the work of the submitting student.
