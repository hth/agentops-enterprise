### Start PostgreSQL
docker compose up -d

### Run the complete test suite
./mvnw clean verify

### Start the application
./mvnw spring-boot:run

### Stop PostgreSQL
docker compose down

### Stop process port
kill -9 $(lsof -t -i:8080)

### Curl to validate login
```
curl -i -u 'user@email.com:password' http://localhost:8080/api/me
```

### AI test
```
curl -i \
  -u 'superadmin@agentops.com:password' \
  -H 'Content-Type: application/json' \
  -d '{"message":"Explain why an order processing queue might become delayed."}' \
  http://localhost:8080/api/ai/generate
```