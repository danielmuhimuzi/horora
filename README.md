Horora - School Scheduling System
Horora is a comprehensive school scheduling and management application developed by DribbleSoft. It provides advanced algorithmic solutions for generating course timetables, exam schedules, surveillance rotations, and exam room allocations.

🚀 Key Features
Course Timetable Generation (HCA): Advanced algorithms to automate class schedules while respecting constraints like common cores, teacher availability, and consecutive hours.
Exam Scheduling (HEA): Intelligent distribution of exams over available time slots.
Surveillance Management (HSE): Automated assignment of teachers to exam surveillance tasks.
Exam Room Allocation: Optimized distribution of students and exams across available rooms.
Data Management: Integration with H2 database for persistent storage.
Exporting & Printing: Support for Excel (Apache POI) and printing functionalities.
Security: Built-in authentication and obfuscation (ProGuard) for intellectual property protection.
🛠️ Technologies Used
Language: Java 17
UI Framework: JavaFX 21
Build Tool: Maven
Database: H2 Database
Libraries:
Apache POI (Excel handling)
Log4j2 (Logging)
ProGuard (Obfuscation)
jpackage (Native installers)
📁 Project Structure
hororaProject/
├── src/main/java/dribblesoft/
│   ├── algorithms/               # General verification logic
│   ├── application/              # Main entry point and UI controllers
│   ├── DatabaseAccess/           # Database interaction layer (H2)
│   ├── DataRepresntation/        # Data models and utility classes
│   ├── horaireCoursAlgorithms/   # Course scheduling (HCA)
│   ├── horaireExamenAlgorithms/  # Exam scheduling (HEA)
│   ├── horaireSurveillanceAlgorithm/ # Surveillance scheduling (HSE)
│   └── salleExamenAlgorithms/    # Exam room allocation
├── src/main/resources/           # FXML, CSS, and Icons
├── pom.xml                       # Maven configuration
└── data/                         # Database storage (local)
⚙️ Getting Started
Prerequisites
Java 17 JDK or higher
Maven 3.6+
Build
To compile the project and handle dependencies:

mvn clean compile
Run
To launch the JavaFX application:

mvn javafx:run
Package
To generate an obfuscated JAR and a native installer:

mvn package
mvn panteleyev-jpackage:jpackage
🏗️ Architecture
The project follows a modular architecture where the algorithmic logic is separated from the UI and data access layers.

Director/Builder Patterns: Used in algorithm packages (e.g., HCADirector, HCACourseBuilder) to manage complex object creation and algorithm execution.
Flyweight Pattern: Employed for efficient memory management of shared data like classes, teachers, and options.
Observer Pattern: Used in UI and long-running algorithm processes to update status in real-time.
Developed with ❤️ by DribbleSoft
