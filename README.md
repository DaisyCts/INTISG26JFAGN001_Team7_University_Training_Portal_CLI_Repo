# University Training Portal — CLI (Java + JDBC + MySQL)

A **command‑line** learning project that manages **Students, Courses, Assignments, and Exams** using **plain Java 21**, **Maven**, **JDBC**, and **MySQL**.  
No frameworks (no Spring, no JPA) — just clean layering: **Model → DAO → Service → CLI**.

---

## ✨ Features

- **Four domains** with CRUD:
  - **Student**: add, list, get by id, update, delete, find by email/enrollment no
  - **Course**: add, list, get by id, update, delete, find by code
  - **Assignment**: add, list, get by id, update, delete, list by course
  - **Exam**: add, list, get by id, update, delete, list by course
- **Unified CLI** (single file `Main.java`) with sub‑menus
- **Plain JDBC** with `PreparedStatement`, try‑with‑resources (auto‑closes `ResultSet/Statement/Connection`)
- **Config via `db.properties`** (no secrets in code)
- **MySQL schema** versioned in the repo (`schema.sql`)
- **Unit tests** for **Services** using **plain JUnit** (no DB / no Mockito — Fake in‑memory DAOs)

---

## 🧱 Tech Stack

- **Language:** Java 21  
- **Build:** Maven  
- **DB:** MySQL (InnoDB)  
- **Persistence:** JDBC (no ORM)  
- **Tests:** JUnit 5 (service tests only; no database)

---

## 📁 Project Structure

```
cli-university-training-portal/
├─ pom.xml
├─ README.md
├─ src
│  ├─ main
│  │  ├─ java/com/cognizant/
│  │  │  ├─ Main.java                       # Unified CLI (all menus)
│  │  │  ├─ config/DbConfig.java            # loads db.properties
│  │  │  ├─ util/DbConnectionFactory.java   # DriverManager.getConnection(...)
│  │  │  ├─ model/                          # POJOs
│  │  │  │  ├─ Student.java
│  │  │  │  ├─ Course.java
│  │  │  │  ├─ Assignment.java
│  │  │  │  └─ Exam.java
│  │  │  ├─ dao/                            # DAO contracts + JDBC implementations
│  │  │  │  ├─ StudentDao.java
│  │  │  │  ├─ CourseDao.java
│  │  │  │  ├─ AssignmentDao.java
│  │  │  │  ├─ ExamDao.java
│  │  │  │  ├─ JdbcStudentDao.java
│  │  │  │  ├─ JdbcCourseDao.java
│  │  │  │  ├─ JdbcAssignmentDao.java
│  │  │  │  └─ JdbcExamDao.java
│  │  │  └─ service/                        # Service interfaces + simple impls
│  │  │     ├─ StudentService.java
│  │  │     ├─ CourseService.java
│  │  │     ├─ AssignmentService.java
│  │  │     ├─ ExamService.java
│  │  │     └─ impl/
│  │  │        ├─ SimpleStudentService.java
│  │  │        ├─ SimpleCourseService.java
│  │  │        ├─ SimpleAssignmentService.java
│  │  │        └─ SimpleExamService.java
│  │  └─ resources/
│  │     ├─ db.properties                   # JDBC URL, user, password, driver
│  │     └─ schema.sql                      # CREATE TABLE scripts
│  └─ test
│     ├─ java/com/cognizant/service/        # Service tests with Fake DAOs (no DB)
│     │  ├─ StudentServiceTest.java
│     │  ├─ CourseServiceTest.java
│     │  ├─ AssignmentServiceTest.java
│     │  └─ ExamServiceTest.java
│     └─ resources/
└─ .gitignore
```

---

## 🛠️ Setup

### 1) Prerequisites
- **JDK 21** installed (`java -version`)
- **Maven 3.9+** (`mvn -v`)
- **MySQL Server** running (default port **3306**)

### 2) Create Database & (optional) App User
```sql
CREATE DATABASE university;

-- Optional: least-privileged app user
CREATE USER 'utp_user'@'localhost' IDENTIFIED BY 'utp_password';
GRANT ALL PRIVILEGES ON university.* TO 'utp_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3) Configure `db.properties`
`src/main/resources/db.properties`
```properties
db.url=jdbc:mysql://localhost:3306/university?useSSL=false&allowPublicKeyRetrieval=true
db.username=utp_user       # or your MySQL user (e.g., root)
db.password=utp_password   # or your MySQL password
db.driver=com.mysql.cj.jdbc.Driver
```

### 4) Create Tables
Open **MySQL Workbench**, select the `university` DB, run `src/main/resources/schema.sql`.

> The schema uses **InnoDB** for transactions + foreign keys.  
> If you used a different DB name, update the `USE ...;` line or select the schema manually and remove `USE`.

---

## ▶️ Build & Run

From project root:

```bash
# compile & package
mvn -q clean package

# run from IDE:
# Right-click Main.main() → Run

# (Optional) run from Maven / JAR (see plugins section below)
```

**CLI Navigation:**
```
Main Menu:
1) Student Service
2) Course Service
3) Assignment Service
4) Exam Service
0) Exit
```

Each sub-menu supports: **List / Add / Update / Delete / Back**.

> Tip: Create **Course(s)** first so **Assignment** and **Exam** inserts have valid `courseId` (foreign key).

---

## 🧪 Testing (Plain JUnit, No Database)

Service tests use **in‑memory Fake DAOs** (HashMap) — no DB, no H2, no Mockito.

Run all tests:
```bash
mvn -q test
```

Run a single class:
```bash
mvn -q -Dtest=StudentServiceTest test
```

> These tests verify **service behavior and wiring** only (not JDBC/SQL).  
> For DAO/SQL validation later, add integration tests with H2 (optional).

---

## 🧩 Design Notes

- **Separation of Concerns**
  - **Model**: data only (POJOs)
  - **DAO**: JDBC + SQL (CRUD + useful finders)
  - **Service**: thin business layer (validation hooks, orchestration)
  - **CLI**: user interaction; delegates to services
- **JDBC Practices**
  - `PreparedStatement` with `?` placeholders
  - try‑with‑resources ensures `ResultSet`, `Statement`, `Connection` are **always closed**
- **DB Defaults**
  - `created_at` is populated in DB (`DEFAULT CURRENT_TIMESTAMP`)
  - DAOs **re‑read** the row after `INSERT` so `createdAt` is present in returned objects

---

## 🔧 Troubleshooting

- **`createdAt = null` after insert**  
  Ensure DAO’s `create()` **re-reads** the record (`return findById(generatedId)`) to include DB defaults.

- **FK constraint fails when adding Assignment/Exam**  
  Create the **Course** first and use the correct **course ID**.

- **Cannot connect to DB**  
  - MySQL is running and listening on `3306`
  - `db.username` / `db.password` are correct
  - DB name in `db.url` matches your created schema
  - Network/proxy/firewall not blocking local DB

- **Maven can’t resolve MySQL driver**  
  Use the correct coordinates in `pom.xml`:
  ```xml
  <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.4.0</version>
  </dependency>
  ```

---

## 📦 Optional Maven Plugins (for convenience)

Add to `pom.xml` if you want to run without IDE or create an executable JAR:

```xml
<build>
  <plugins>
    <!-- Run main class -->
    <plugin>
      <groupId>org.codehaus.mojo</groupId>
      <artifactId>exec-maven-plugin</artifactId>
      <version>3.5.0</version>
      <configuration>
        <mainClass>com.cognizant.Main</mainClass>
      </configuration>
    </plugin>

    <!-- Create runnable JAR -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-jar-plugin</artifactId>
      <version>3.3.0</version>
      <configuration>
        <archive>
          <manifest>
            <mainClass>com.cognizant.Main</mainClass>
          </manifest>
        </archive>
      </configuration>
    </plugin>
  </plugins>
</build>
```

Then:

```bash
# run from Maven
mvn -q exec:java

# build & run the JAR
mvn -q clean package
java -jar target/university-training-portal-1.0.0.jar
```

---

## 🗺️ Roadmap (Nice-to-have Enhancements)

- Input validation (email pattern, date `YYYY-MM-DD`)
- Search filters (by course code, by enrollment no)
- Pagination for lists
- Export/import CSV
- DAO integration tests (H2 in MySQL mode) to validate SQL end‑to‑end
- Docker Compose for MySQL dev environment

---

## 📄 License

This project is for learning purposes. Choose a license you prefer (e.g., MIT):

```text
MIT License — Copyright (c) 2026
```

---

## 🙌 Acknowledgements

Built as a hands‑on learning project to practice **Java + JDBC + SQL** with clean layering and CLI interaction.
