# Test report: Library Management System

Run on 2026-12-13 with JDK 21 (compiled for Java 17), JUnit 5.10.1 console launcher.
**Result: 14 tests run, 14 passed, 0 failed.**

| # | Area | What is checked | Result |
| --- | --- | --- | --- |
| 1 | Strategy | Fines at 0, 1 and many days late, including the grace period | Pass |
| 2 | Decorator | Three stacked add-ons give the right fee, days and description | Pass |
| 3 | Observer | All subscribers are told, a removed one is not | Pass |
| 4 | Command | Undo with an empty history is safe | Pass |
| 5 | Adapter | Gateway codes become success or failure results | Pass |
| 6 | Workflow | Borrow, reserve, return late, pay and pick up | Pass |
| 7 | Command | Undo borrow removes the loan and its fee | Pass |
| 8 | Command | Undo return restores the loan and the queue | Pass |
| 9 | Command | Undo reserve and undo cancel | Pass |
| 10 | Command | A paid fine blocks undo of the return | Pass |
| 11 | Strategy | Changing the rule at runtime changes the next fine | Pass |
| 12 | Adapter | A failed payment keeps the balance | Pass |
| 13 | Observer | An overdue item reminds the member and the desk | Pass |
| 14 | Command | Undo is refused when it would lend one copy twice | Pass |

A scripted console session was also run through reservation, late return, payment,
refused undo, stacked add-ons, the desk dashboard and a change of fine rule.
