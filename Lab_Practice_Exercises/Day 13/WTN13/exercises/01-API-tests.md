# Exercise 1 | REST test cases
GenAI prompt: Design positive, negative and boundary cases for this student API. Use generated IDs and clean up in reverse dependency order.
Run the Postman collection in order with a 500 ms delay. The automated check also retries Kafka delivery.

| Test | Request under /api | HTTP | Extra check |
|---|---|---|---|
| 1. Register student | POST students | 201 | studentName=Harsha |
| 2. Duplicate email | POST students | 409 | - |
| 3. Invalid email | POST students | 400 | - |
| 4. Blank name | POST students | 400 | - |
| 5. Read student | GET students/{{sid}} | 200 | department=CSE |
| 6. Change department | PUT students/{{sid}} | 200 | department=AIDS |
| 7. Add course | POST courses | 201 | cid |
| 8. Read course | GET courses/{{cid}} | 200 | credits=4 |
| 9. Change credits | PUT courses/{{cid}} | 200 | credits=3 |
| 10. Course lookup via student service | GET students/catalog | 200 | available=true |
| 11. Record marks | POST marks | 201 | marks=88 |
| 12. Above maximum | POST marks | 400 | - |
| 13. Below minimum | POST marks | 400 | - |
| 14. Read marks | GET marks/{{mid}} | 200 | marks=88 |
| 15. Update marks | PUT marks/{{mid}} | 200 | marks=100 |
| 16. List students | GET students | 200 | - |
| 17. List courses | GET courses | 200 | - |
| 18. List marks | GET marks | 200 | - |
| 19. Kafka registration received | GET marks/registrations | 200 | event |
| 20. Prevent deleting student with marks | DELETE students/{{sid}} | 409 | - |
| 21. Delete marks | DELETE marks/{{mid}} | 204 | - |
| 22. Delete courses | DELETE courses/{{cid}} | 204 | - |
| 23. Delete students | DELETE students/{{sid}} | 204 | - |
| 24. Deleted student | GET students/{{sid}} | 404 | - |
