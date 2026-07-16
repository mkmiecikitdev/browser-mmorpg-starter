# Browser MMORPG Starter

An open-source starter framework for building a browser-based 2D MMORPG, with a reactive Java backend talking to a React + Phaser client over a custom binary WebSocket protocol.

I documented the design and implementation of this project in a blog series, starting here: [Building an Indie MMORPG — Part 1: Overview](https://www.michalkmiecik.com/blog/indie-mmorpg-part-1-overview).

## Tech stack

- **Backend**: Java 21, Spring WebFlux on Reactor Netty, multi-module Maven build (`websocket`, `logic`, `logic-interfaces`)
- **Protocol**: custom binary protocol over WebSocket (command codes + hand-rolled serializers/deserializers instead of JSON)
- **Frontend**: React + Phaser (TypeScript)
- **Database**: MongoDB
- **Auth**: JWT
- **Infrastructure**: Docker Compose (dev mode with live reload, prod mode with optimized images)

## 🚀 Quick Start

```bash
git clone https://github.com/mkmiecikitdev/browser-mmorpg-starter.git
cd browser-mmorpg-starter

# Create local env files from the templates and fill in your own values
cp server/.env_server.example server/.env_server
cp browser-client/.env.example browser-client/.env

docker compose up --build
```

- Frontend → [http://localhost:3000](http://localhost:3000)
- Backend → [http://localhost:8080](http://localhost:8080)
- MongoDB → `localhost:27017`

> `server/.env_server` and `browser-client/.env` are gitignored — never commit real secrets. Generate your own `JWT_SECRET` (at least 32 bytes) and pick your own `MONGO_PASS`.

## Prerequisites

- [Docker & Docker Compose](https://docs.docker.com/get-docker/) (enough for the Quick Start)
- [Node.js](https://nodejs.org/) (v18+) — only for running the client outside Docker
- [Java JDK 21](https://adoptium.net/) — only for running the server outside Docker (`./mvnw` wrapper is included)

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

## 2. Run the browser client (frontend only)

```bash
cd browser-client
cp .env.example .env   # if you haven't already
npm install
npm run start
```

Runs on [http://localhost:3000](http://localhost:3000)

## 3. Run the server (backend only)

```bash
cd server
cp .env_server.example .env_server   # if you haven't already, then fill in values
./mvnw -f websocket/pom.xml spring-boot:run -DskipTests
```

Runs on [http://localhost:8080](http://localhost:8080)

## 4. Clean up containers & database

To stop and remove all containers **with MongoDB data**:

```bash
docker compose down -v
```

## ✅ Health checks

Each service has built-in healthchecks:

- Browser client → `http://localhost:3000`
- Server → `http://localhost:8080`
- MongoDB → waits for startup before the backend runs

## 🛠️ Production setup (MongoDB in the cloud)

For production, you should use **MongoDB Atlas** (or any managed MongoDB service) instead of the local container.

1. Create a MongoDB cluster on [MongoDB Atlas](https://www.mongodb.com/atlas/database).
2. Update your `server/.env_server` file with your Atlas credentials, for example:

   ```env
   JWT_SECRET=please-generate-a-random-secret-at-least-32-bytes-long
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

## ⚠️ Troubleshooting

- If you see errors about **ports already in use** (`3000`, `8080`, `27017`), update the `ports` section in `docker-compose.yml`, for example:

  ```yaml
  ports:
    - "3001:3000" # frontend
    - "8081:8080" # backend
    - "27018:27017" # mongo
  ```

- If problems persist, [open an issue](https://github.com/mkmiecikitdev/browser-mmorpg-starter/issues).

## 📝 Notes

- Backend environment variables live in `server/.env_server` (required, created from `server/.env_server.example`).
- Initial MongoDB setup script: [`mongodb-init.sh`](./mongodb-init.sh)
- Data is persisted in a named Docker volume `mongodb_data`.

## License

[MIT](./LICENSE)
