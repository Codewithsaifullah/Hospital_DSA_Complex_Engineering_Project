# Intelligent Hospital Emergency and Resource Management System
## DSA Complex Engineering Project – Java Swing

**Assignment title:** Intelligent Hospital Emergency and Resource Management System using Data Structures and Algorithms  
**Subject:** Data Structures and Algorithms (DSA)  
**Assigned by:** Professor Dr. Irfana Memon  
**Developed by:** Saifullah Ashique (25CSE27) – Individual Project  
**Department:** Computer Systems Engineering  
**Technology:** Java Swing, manually implemented DSA, CSV file handling  
**Copyright:** © 2026 – Saifullah Ashique (25CSE27). All rights reserved.

## Staff login
Use the credentials in `LOGIN_CREDENTIALS.txt`:
- Username: `admin@hospital.com`
- Password: `Hospital@2026`

The login is local to this desktop demonstration. Use the Logout button in the top-right corner to return to the login screen.

## Run
1. Extract this ZIP.
2. Install JDK 8 or later (JDK 17/21 recommended).
3. Open the extracted folder in VS Code.
4. Run `run.bat`, or use:
   `javac -encoding UTF-8 -d out src\Main.java`
   `java -cp out Main`

No Qt, Maven, Gradle, database, or external Java library is required.

## Included functionality
- Secure staff login and logout flow.\n- Dashboard with patient, waiting, critical and bed counts.
- Patient registration with input validation and duplicate-ID prevention.
- Patient records table, search by ID, mark treated.
- Emergency queue ordered using a custom binary min-heap.
- Demo doctor and bed availability with assignment of next priority patient.
- Custom singly linked list, hash table with chaining, BST, linked FIFO queue.
- Merge sort, insertion sort, linear search and binary search implementations.
- CSV persistence in `data/patients.csv`.
- Fictional sample records auto-loaded from the included CSV.

## Priority logic
CRITICAL → HIGH → MEDIUM → LOW. If severity is equal, lower arrival number comes first. This is an academic demonstration rule, not a medical triage standard.

## Scope and safety
This is a classroom simulation, not a real hospital information system or clinical decision-support tool. All seeded names and details are fictional. Do not enter real patient data. Doctor/bed records are demo resources.

## Known limitations
- Login is a local demonstration credential, not production-grade identity management or multi-user authentication.
- CSV is used instead of a database.
- BST is not self-balancing; worst-case search can be O(n).
- The performance timing panel is illustrative, not a formal benchmark.
- No real clinical workflows, prescriptions or diagnosis.


## Visual refresh
The latest build includes gradient depth-style buttons with hover/pressed states, improved tab navigation, dashboard quick actions, refined patient registration fields, and a vector project identity panel on About.


## Login-first and navigation visibility update
The application now opens the staff login screen first on every fresh launch. The main workspace is created only after valid authentication. Login footer credits Saifullah Ashique (25CSE27); the About page includes the individual developer identity, QUEST Nawabshah and 25 Batch / DSA details. Navigation tabs use a custom-painted hover/selected state with explicit text colours to keep labels readable.
