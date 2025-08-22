# Forge Your 2D MMO - Starter Kit

This repository contains everything you need to run a **browser-based MMO starter kit**:

- **Backend**: Java 21 + Spring WebFlux
- **Frontend**: React + Phaser
- **Database**: MongoDB (via Docker)

---

## 🚀 Quick Start

Run the entire stack in development mode:

```bash
git clone <this-repo-url>
cd <this-repo>
docker compose up --build
```

- Frontend → [http://localhost:3000](http://localhost:3000)
- Backend → [http://localhost:8080](http://localhost:8080)
- MongoDB → `localhost:27017`

---

## 🔹 Prerequisites

- [Node.js](https://nodejs.org/) (v18+ recommended)
- [Java JDK 21](https://adoptium.net/) (for Spring backend)
- [Maven Wrapper](https://maven.apache.org/wrapper/) (`./mvnw` is already included)
- [Docker & Docker Compose](https://docs.docker.com/get-docker/)

---

## 1. Run the full stack with Docker Compose

### Development mode (with live reload)

```bash
docker compose up --build
```

### Production mode (optimized containers)

```bash
MODE=prod docker compose up -d --build
```

Stack runs on:

- **Frontend** → [http://localhost:3000](http://localhost:3000)
- **Backend** → [http://localhost:8080](http://localhost:8080)
- **MongoDB** → `localhost:27017`

---

## 2. Run the browser client (frontend only)

```bash
cd browser-client
npm install
npm run start
```

Runs on [http://localhost:3000](http://localhost:3000)

---

## 3. Run the server (backend only)

```bash
cd server
./mvnw -f websocket/pom.xml spring-boot:run -DskipTests
```

Runs on [http://localhost:8080](http://localhost:8080)

---

## 4. Clean up containers & database

To stop and remove all containers **with MongoDB data**:

```bash
docker compose down -v
```

---

## ✅ Health checks

Each service has built-in healthchecks:

- Browser client → `http://localhost:3000`
- Server → `http://localhost:8080`
- MongoDB → waits for startup before the backend runs

---

## 🛠️ Production setup (MongoDB in the cloud)

For production, you should use **MongoDB Atlas** (or any managed MongoDB service) instead of the local container.

1. Create a MongoDB cluster on [MongoDB Atlas](https://www.mongodb.com/atlas/database).
2. Update your `server/.env_server` file with your Atlas credentials, for example:

   ```env
   JWT_SECRET="your-secure-secret"
   MONGO_USER=atlasUser
   MONGO_PASS=yourAtlasPassword
   MONGO_DB=evoloria
   MONGO_HOST=cluster0.abcd123.mongodb.net
   MONGO_PORT=27017
   ```

   > Note: `spring.data.mongodb.uri` in `application.properties` will automatically use these values.

3. Remove or disable the local `mongodb` service in `docker-compose.yml`.
4. Rebuild and restart the stack:

   ```bash
   MODE=prod docker compose up -d --build
   ```

---

## ⚠️ Troubleshooting

- If you see errors about **ports already in use** (`3000`, `8080`, `27017`), update the `ports` section in `docker-compose.yml`, for example:

  ```yaml
  ports:
    - "3001:3000" # frontend
    - "8081:8080" # backend
    - "27018:27017" # mongo
  ```

- If problems persist or you have questions, feel free to contact me:  
  📧 **contact@launchmmo.com**

---

## 📝 Notes

- Environment variables for the backend are stored in `server/.env_server` (required).
- Example `.env_server` for local dev:
  ```env
  JWT_SECRET="my-very-long-secret-key-that-is-at-least-32-bytes!"
  MONGO_USER=backend
  MONGO_PASS=YFyxb9ZPnhoj
  MONGO_DB=evoloria
  MONGO_HOST=mongodb
  MONGO_PORT=27017
  ```
- Initial MongoDB setup script: [`mongodb-init.sh`](./mongodb-init.sh)
- Data is persisted in a named Docker volume `mongodb_data`.
