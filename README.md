1. To run browser client:

```
cd browser-client
npm install
npm run start
```

2. To run server:

```
cd server
./mvnw -f websocket/pom.xml spring-boot:run -DskipTests
```

---

Run docker compose during develop:
```
docker compose up --build
```

Run docker compose as prod:
```
MODE=prod docker compose up -d --build
```

Remove all container with mongodb data
```
docker compose down -v  
```