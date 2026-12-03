# DSA Complexity Notes

| Structure / Operation | Complexity |
|---|---|
| Linked list search | O(n) |
| Linked list append in this implementation | O(n) |
| Binary min-heap insert | O(log n) |
| Binary min-heap remove-min | O(log n) |
| Binary min-heap peek | O(1) |
| Hash lookup | O(1) average, O(n) worst |
| Ordinary BST search | O(log n) average in balanced shape, O(n) worst |
| Linked queue enqueue/dequeue | O(1) |
| Merge sort | O(n log n) time, O(n) auxiliary space |
| Linear search | O(n) |
| Binary search | O(log n), sorted input required |

The heap comparator sorts by severity first (CRITICAL, HIGH, MEDIUM, LOW) and arrival order second. The application rebuilds indexes from CSV on startup. Timing output is machine-dependent and illustrative.
