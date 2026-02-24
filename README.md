*******************************************************************************
*                                                                             *
*      HORORA - ADVANCED SCHOOL SCHEDULING & MANAGEMENT SYSTEM                *
*                                                                             *
*                    Developed by DribbleSoft (2025-2026)                     *
*                                                                             *
*******************************************************************************

1. INTRODUCTION
===============
Horora is a professional-grade Java application designed to solve complex 
scheduling problems in educational institutions. It provides automated 
solutions for course timetables, exam sessions, surveillance rotations, 
and student-to-room allocations. 

The system leverages sophisticated heuristic algorithms to handle a wide range 
of constraints, ensuring conflict-free schedules while optimizing resource 
utilization (teachers, classrooms, and time).


2. KEY FEATURES
===============

2.1 Course Timetable Generation (HCA)
-------------------------------------
- Automates the creation of weekly schedules.
- Handles common core courses (tronc commun) across multiple classes.
- Respects teacher availability and maximum consecutive hour constraints.
- Weighted placement logic: prioritizes complex courses with more hours and 
  shared resources.

2.2 Exam Scheduling (HEA)
-------------------------
- Distributes exams across defined blocus and session periods.
- Categorizes exams into 'Blocus', 'Major', and 'Minor' to optimize 
  distribution.
- Minimizes student stress by spacing out major examinations.

2.3 Surveillance Management (HSE)
---------------------------------
- Automatically assigns teachers to exam surveillance duties.
- Ensures fair distribution of workload among staff.
- Prevents scheduling conflicts between teacher invigilation and other tasks.

2.4 Exam Room Allocation
------------------------
- Intelligent mapping of students to exam halls based on room capacity.
- Supports multi-course invigilation in a single large hall.
- Manages banc/row configurations for optimized seating.

2.5 Data & Reporting
--------------------
- Integrated H2 database for local persistence.
- Export results to Microsoft Excel (.xlsx) using Apache POI.
- Real-time progress monitoring for long-running algorithm executions.


3. TECHNICAL STACK
==================

- Programming Language: Java 17 (LTS)
- UI Framework: JavaFX 21 (with FXML and CSS)
- Build System: Maven 3.8+
- Database: H2 Database Engine (embedded mode)
- Logging: Log4j 2.20.0
- Security: ProGuard 7.2.2 (Code Obfuscation)
- Deployment: jpackage (Native Windows Installers)


4. PROJECT ARCHITECTURE
=======================

The project follows a modular and highly decoupled architecture:

- dribblesoft.algorithms: Contains core verification and constraint-checking 
  logic.
- dribblesoft.application: Main entry point, JavaFX controllers, and UI 
  management.
- dribblesoft.DatabaseAccess: Data persistence layer. 
    * RootAccess: Includes HororaConnection and Select/Insert/Update builders.
    * Triggers: Custom SQL-like triggers (BSalleEX, BCours, etc.) implemented 
      in Java for data integrity.
    * EmbeddedSqlScripts: Centralized SQL DDL and DML constants.
- dribblesoft.DataRepresntation: Rich domain model.
    * DataModel: Base entities (Cours, Prof, Classe, SalleExamen).
    * Horaire_Cours / horaireExamen: Specialized structures for temporal data.
- dribblesoft.flyWeight: Implementation of the Flyweight pattern for 
  efficient memory management of shared entity instances.
- Algorithm Packages (horaireCoursAlgorithms, etc.):
    * Director Pattern: Manages the orchestration of the algorithm phases.
    * Builder Pattern: Construct complex internal representations for 
      computations.
    * Signal/Placement Handlers: Manage the heuristic search and backtracking 
      logic.


5. DATABASE SCHEMA HIGHLIGHTS
=============================

The system uses a relational schema with several key tables:
- INFORMATIONS_GENERALES: System-wide configuration.
- SECTION / CLASSE: Organizational hierarchy.
- ENSEIGNANT: Teacher profiles and specialties.
- COURS / CONTRAINTE_COURS: Course definitions and their specific constraints 
  (hours per week, consecutive hours).
- SALLE_EXAMENS: Physical resource management including capacity metrics.


6. GETTING STARTED
==================

6.1 Prerequisites
-----------------
- JDK 17 or higher installed and JAVA_HOME set.
- Maven 3.6.0+ installed.

6.2 Build Instructions
----------------------
From the project root, run:
    mvn clean compile

6.3 Running the Application
---------------------------
To start the JavaFX GUI:
    mvn javafx:run

6.4 Packaging & Obfuscation
---------------------------
To generate a production-ready obfuscated JAR:
    mvn package

To generate a native Windows installer:
    mvn panteleyev-jpackage:jpackage


7. ALGORITHMIC APPROACH
=======================

The Horora engine uses a "Shuffle & Sort" heuristic combined with 
backtracking-capable placement handlers:
1. Weighting: Each entity (e.g., a Course) is assigned a weight based on its 
   difficulty to place (number of hours, teacher constraints, etc.).
2. Sorting: Elements are sorted in descending order of weight (Hardest First).
3. Iterative Placement: The engine attempts to find a valid slot. If no 
   valid slot is found immediately, it uses randomization (Shuffling) and 
   re-attempts within a defined time limit (default 20 minutes for HCA).
4. Real-time Feedback: An Observer pattern updates the UI via a 
   ProgressionMonitor.


8. SECURITY & INTELLECTUAL PROPERTY
===================================

To protect the algorithmic proprietary logic, the project utilizes ProGuard 
during the Maven 'verify' phase. 
- All core 'dribblesoft' classes are obfuscated.
- Critical entry points and reflection-heavy components (like JavaFX and H2) 
  are preserved via specific keep-rules in pom.xml.


9. ADOPTION & CASE STUDIES
==========================
Horora is already making a significant impact in the Democratic Republic of 
Congo. In the city of LUBUMBASHI, three major schools currently rely on the 
system for their scheduling needs:
- Collège UFUNDI
- Collège Technique MWAPUSUKENI
- Collège IMARA


10. CREDITS
===========
Developed by DribbleSoft.
For support or further inquiries, please refer to the internal documentation.

*******************************************************************************
*                          (c) 2025 DribbleSoft                               *
*******************************************************************************
