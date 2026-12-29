# Exercise 2 | Why Spring Boot could not start

**GenAI prompt**  
Explain the earlier student service error "Unable to determine Dialect without JDBC metadata" and propose a way to find the actual failure.

**Diagnosis**  
During contextLoads, Hibernate needs a JDBC connection to identify MySQL. In the earlier Day 12 report, MySQL rejected root@localhost. Hibernate then lacked the metadata and the entityManagerFactory could not start. Surefire summarized the failure. The latest Day 13 summary alone cannot establish that the same cause occurred.

**Debugging steps for the original JPA project**

1. Open PowerShell in the failing module, alongside pom.xml. Read its existing reports with the command below.
2. Find the first underlying SQLException. Access denied points to user, password or grants. Unknown database means the schema name must be checked. Connection refused suggests the server or port is unavailable.
3. Compare the active Spring profile, JDBC URL, host, database name, user and any environment variable overrides. Test with the same account and database using the MySQL client, entering the password at the prompt. Keep credentials out of screenshots.
4. Correct the failing setting in that project only if you intend to repair it. Retry mvn test and look for zero errors. A forced dialect can hide the first symptom while leaving authentication broken.

```powershell
Select-String -Path 'target\surefire-reports\*.xml' -Pattern 'Access denied|Unknown database|Connection refused|SQLException|Caused by:' | Select-Object -First 10
```

**Day 13 implementation**  
The new project uses Spring JDBC and a dedicated Docker database. It has no dependency on your Windows MySQL root password. Use 04-LOGS.cmd if the services fail and check the database health in the container list.
