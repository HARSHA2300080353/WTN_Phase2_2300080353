# WTN Day 13 | GenAI and backend evaluation

## Start on Windows 11

1. Download the ZIP. Right-click it, choose Extract All and use C:\WTN LAB as the destination. Open the new WTN13 folder that contains 01-START.cmd. Keep it separate from your existing Day 13 folder.
2. Start Docker Desktop using Linux containers. Wait for the engine to be ready. Allow enough memory for seven running containers. Around 5–6 GB available to Docker is a practical starting point. The first run needs internet access for images and Maven dependencies.
3. Double-click 01-START.cmd. It builds all modules with Maven and Java 21 in Docker, runs 11 JUnit/Mockito tests, starts MySQL, Kafka, topic creation, Eureka, three services and the gateway, then starts verification. Initial downloads may take several minutes. The storage helper sets permissions only on the new Kafka volume. A storage or topic container exiting with code 0 is expected.
4. Look for DAY 13 VERIFIED. This appears only after the gateway tests, Swagger discovery, Kafka receipt and MySQL sample checks succeed. The test creates temporary API records and deletes them after use. Registration audit IDs remain. A successful run can therefore show an empty student list.
5. Double-click 02-VERIFY.cmd to repeat verification without rebuilding. Run 03-STOP.cmd after finishing. Data stays in Docker volumes. Run 01-START.cmd again to resume.
6. To inspect or edit code, open the WTN13 folder in VS Code. Re-run 01-START.cmd after changes. The build cache can reuse unchanged layers. To force a fresh test run from PowerShell here, run docker build --no-cache --progress=plain -t wtn13-local-lab:v1 .

## What to open

| Component | Browser or file |
|---|---|
| Eureka | http://localhost:18761 |
| Gateway | http://localhost:18080/api/students |
| Student Swagger | http://localhost:18081/swagger-ui/index.html |
| Course Swagger | http://localhost:18082/swagger-ui/index.html |
| Marks Swagger | http://localhost:18083/swagger-ui/index.html |
| Exercise 1 | exercises/01-API-tests.md and Day13.postman_collection.json |
| Exercise 2 | exercises/02-Exception.md |
| Exercise 3 | sql/02-verify.sql and exercises/03-SQL-results.txt |
| Exercise 4 | exercises/04-Review.md |
| Exercise 5 | architecture.png, five Maven modules, Dockerfile, compose.yaml and verification |

The architecture diagram shows host ports. Internally each Java container listens on 8080. Services register with Eureka and the gateway resolves their names. The student catalog endpoint calls Courses through a load-balanced RestTemplate and Resilience4J. The four-call window opens at 50% failures after at least two calls. After 15 seconds it permits two half-open trials. A successful pair closes it.

## Postman and screenshots

1. In Postman desktop select Import and choose Day13.postman_collection.json. Click the collection, Run, select all 24 requests in order, set delay to 500 ms and run once. Use the local desktop agent. Unique email and course names plus generated IDs are handled automatically. Confirm all assertions pass. If only the Kafka check is early, run again with a longer delay.
2. For persistent examples, send Register student, Add course and Record marks manually in that order. Their scripts save the IDs. GET /api/marks/registrations should include the student ID after a few seconds. The receipt is an audit record. A grade requires an explicit marks request.
3. For the fallback demo, double-click 05-FALLBACK.cmd while the stack is up. It stops only this project's courses container. Follow its prompt to restart it. If interrupted, use 01-START.cmd. After discovery recovers, call http://localhost:18080/api/students/catalog twice and check available=true.
4. For live database rows open PowerShell inside WTN13 and run the following read-only command. The separate verification SQL uses session-only temporary tables and leaves these rows alone.

```powershell
Get-Content .\sql\03-live.sql | docker compose -p wtn13isolated -f compose.yaml exec -T -e MYSQL_PWD=day13_local db mysql -ulab -t campus
```

**Suggested output screenshots only**  
Capture the Postman run summary, MySQL result rows with PASS, Eureka with all four clients UP, Swagger with an executed request, the Kafka receipt matching the registered ID, the circuit fallback and the Maven test totals. Exercises 2 and 4 are written answers. Keep the files themselves. The document does not specify a screenshot count.

## Troubleshooting and isolation

- Docker Desktop, Compose v2 or newer and internet for the initial build are required. No Windows MySQL credentials, host Maven changes or local Kafka setup are needed. Lab-only credentials are in Compose. MySQL and Kafka have no published host ports. Use synthetic data. This local demonstration has no authentication.
- The scripts use Compose project wtn13isolated and local image wtn13-local-lab:v1. Use this name for this lab only. No pruning, volume deletion or global stop commands are included. Host ports 18080–18083 and 18761 must be free. If occupied, leave other projects alone and resolve the port conflict before running.
- If verification times out, inspect 04-LOGS.cmd and run 02-VERIFY.cmd again when services are ready. For Docker download errors check connectivity and retry START. If Docker reports exit 137, check memory allocation. If building fails, keep the first Maven error above BUILD FAILURE.
- Tests are independent of your original projects. The ZIP contains source and scripts. Its first run builds the executable jars. The lab uses Spring Boot 3.5.15, Spring Cloud 2025.0.3 and a shared MySQL schema with foreign keys. Use this pinned setup for local coursework only.

## GitHub submission when ready

The lab asks for source, repository URL, Postman collection, database scripts and architecture diagram. Create an empty GitHub repository when you are ready to upload. In PowerShell inside this extracted WTN13 folder only, use the commands below after replacing the example URL. Review git status before committing. If a parent folder is already a repository, follow your existing repository layout instead of initializing a nested repository.

```powershell
git init -b main
git add .
git status
git commit -m "Complete WTN Day 13 student management lab"
git remote add origin https://github.com/YOUR-USERNAME/WTN13.git
git push -u origin main
```

No repository has been published. Include your actual repository URL with your submission.
