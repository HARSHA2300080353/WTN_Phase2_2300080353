
# Direct Service Access vs API Gateway Access

## Objective

To compare accessing individual microservices directly
with accessing microservices through Spring Cloud Gateway.

## Direct Service Access

Student Service:
http://localhost:8081/students

Course Service:
http://localhost:8082/courses

Marks Service:
http://localhost:8083/marks

## Gateway Access

Student Service:
http://localhost:8080/api/students

Course Service:
http://localhost:8080/api/courses

Marks Service:
http://localhost:8080/api/marks

## Comparison

| Feature | Direct Access | Gateway Access |
|---|---|---|
| Entry Point | Multiple | Single |
| Port | Different service ports | Common port 8080 |
| Routing | Client selects service | Gateway routes requests |
| Service Discovery | Not used by direct client | Eureka |
| Load Balancing | Not provided by direct URL | Spring Cloud LoadBalancer |
| Security | Individual service configuration | Can centralize security |
| Monitoring | Individual services | Can centralize monitoring |
| Port Changes | Client URL must change | Gateway URL remains unchanged |
| Scalability | More client-side management | Simplified client access |

## Result

Both direct service access and Gateway access return
equivalent responses when the services are available.

The API Gateway provides a centralized entry point,
service discovery-based routing and load balancing.

## Conclusion

Spring Cloud Gateway simplifies microservice communication
by allowing clients to access multiple services through
a single entry point without knowing their individual ports.
