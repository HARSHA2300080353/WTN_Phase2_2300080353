# Exercise 4 | GenAI review of StudentService.java

**Prompt**  
Review students/src/main/java/lab/students/StudentService.java for correctness, data consistency, performance and maintainability. Suggest changes with a way to test each one.

**Findings**

1. create() generates a UUID and writes the student and pending event in one transaction. This keeps publication retryable after a broker outage. The publisher can still deliver twice if it crashes after acknowledgement. RegistrationConsumer handles repeated IDs with a unique key and an upsert. Add a database integration test that replays one event twice and checks for one registration.
2. The email constraint prevents duplicates even under concurrent requests. The generic 409 handler also catches foreign key errors. Separate duplicate and reference exceptions to provide clearer feedback. Test with the duplicate and protected-delete cases in Postman.
3. list() returns every row ordered by ID. Add a bounded page size and an indexed cursor for larger classes. Check two successive pages for overlap.
4. get() uses a parameterized query and a clear 404. Returning Map makes response field mistakes difficult to catch at compile time. Replace maps with StudentResponse records and verify the OpenAPI response schema.
5. Deleting a student preserves the registration audit ID. The outbox models registrations only. If downstream services need current enrolment, add a separate deletion event with ordering and a retention policy.
6. The shared campus schema enforces references across services for this lab. Separate service databases would require independent validation and synchronization. Keep this tradeoff explicit before deploying the design elsewhere.

**Test evidence to collect**  
RegistrationTest covers insertion and event queuing with Mockito. StudentServiceTest checks read, missing ID and delete behavior. The verification script exercises the real gateway and consumer. Only the live run demonstrates network and transaction behavior.
