# Master Prompt and Project Specification

Design an academic desktop application titled **Intelligent Hospital Emergency and Resource Management System using Data Structures and Algorithms**.

## Source assignment requirements
- Patient registration and record management.
- Patient prioritization by emergency severity.
- Efficient waiting queue management.
- Doctor and hospital bed allocation.
- Emergency case searching and retrieval.
- Treatment status management.
- Ranking and scheduling of emergency cases.
- Searching and sorting patient records.
- Performance analysis of implemented data structures and algorithms.

## Implementation decisions
- Language: Java.
- GUI: Java Swing.
- Persistence: TXT/CSV file handling, no database.
- DSA structures must be implemented manually, not substituted by Java Collections for the core algorithm demonstrations.
- Project mode: Individual.
- Developer: Saifullah Ashique (25CSE27).
- Faculty: Professor Dr. Irfana Memon.
- Department: Computer Systems Engineering.

## Data structures in source
1. Singly linked list – master patient records.
2. Binary min-heap – emergency severity priority.
3. Hash table with separate chaining – ID index.
4. Binary search tree – name index.
5. Linked FIFO queue – queue primitive.
6. Merge sort – sorting demonstration.
7. Insertion sort – ID ordering for binary search.\n8. Linear search and binary search – patient ID lookup demonstrations.

## Acceptance checks
- Compiles with JDK 8+.
- Opens a Swing desktop GUI.
- Patient registration persists to CSV.
- Duplicate IDs are rejected.
- Queue orders severity and arrival tie-break correctly.
- Search by ID works.
- Assigning a priority patient consumes a demo doctor and bed.
- Marking treated releases assigned demo resources.
- Data remains after restart.
