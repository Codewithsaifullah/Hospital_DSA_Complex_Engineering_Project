# User Guide and Testing

## Demonstration workflow
1. Run `run.bat`.
2. Dashboard shows summary cards.
3. Open Register Patient and enter a unique patient ID and details.
4. Open Patient Records; search by ID.
5. Open Emergency Queue to view priority order.
6. Open Resources and click Assign Next Priority Patient.
7. Select a patient in records and click Mark Treated to release the demo doctor/bed.
8. Close and reopen the application to verify CSV persistence.

## Test checklist
- [ ] App opens with JDK installed.
- [ ] Sample patients load.
- [ ] Valid patient registration succeeds.
- [ ] Duplicate ID is rejected.
- [ ] Empty fields are rejected.
- [ ] Invalid age is rejected.
- [ ] Search finds an existing ID.
- [ ] Missing ID shows not found.
- [ ] CRITICAL appears before HIGH, MEDIUM and LOW.
- [ ] Equal severity respects arrival order.
- [ ] Resource assignment uses an available doctor and bed.
- [ ] Mark Treated releases assigned resources.
- [ ] CSV persists after restart.
- [ ] DSA analysis sorting/search demo runs.

## Viva questions
1. Why use a linked list for master records?
2. Why is a heap suitable for emergency priority scheduling?
3. Explain min-heap insertion and deletion.
4. What is hashing and what is a collision?
5. How does separate chaining work?
6. What is a BST and why can it become skewed?
7. Difference between FIFO queue and priority queue?
8. Why does binary search require sorted data?
9. Explain merge sort and its complexity.
10. What is time and space complexity?
11. Why is arrival order a tie-breaker?
12. Why use CSV instead of a database in this project?
13. How are data structures rebuilt after restart?
14. What are project limitations?
15. Why is the sample data fictional?
