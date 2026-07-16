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

# Create local env files from the templates
cp server/.env_server.example server/.env_server
cp browser-client/.env.example browser-client/.env

# Open server/.env_server and replace every CHANGEME value
# (generate the JWT secret with: openssl rand -base64 48)

docker compose up --build
```

- Frontend → [http://localhost:3000](http://localhost:3000)
- Backend → [http://localhost:8080](http://localhost:8080)
- MongoDB → `127.0.0.1:27017` (bound to localhost only)

> `server/.env_server` and `browser-client/.env` are gitignored — never commit real secrets. The database user and credentials are created inside the local MongoDB container on its **first** start, so if you change them later, reset the database with `docker compose down -v` and start again.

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
- **MongoDB** → `127.0.0.1:27017` (bound to localhost only)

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

## 🛠️ Deploying beyond local

This template is intentionally local-first and has no ties to any cloud provider. If you deploy it somewhere real:

- Point the backend at your own MongoDB by overriding `MONGO_HOST`, `MONGO_PORT`, `MONGO_USER`, `MONGO_PASS` and `MONGO_DB` (the connection string in `application.properties` is built from these), and remove the local `mongodb` service from `docker-compose.yml`.
- Set the env vars through your deployment platform's secret management — never commit them.
- Use a freshly generated `JWT_SECRET` per environment.

## ⚠️ Troubleshooting

- If you see errors about **ports already in use** (`3000`, `8080`, `27017`), update the `ports` section in `docker-compose.yml`, for example:

  ```yaml
  ports:
    - "3001:3000" # frontend
    - "8081:8080" # backend
    - "127.0.0.1:27018:27017" # mongo
  ```

- If problems persist, [open an issue](https://github.com/mkmiecikitdev/browser-mmorpg-starter/issues).

## 📝 Notes

- Backend environment variables live in `server/.env_server` (required, created from `server/.env_server.example`).
- Initial MongoDB setup script: [`mongodb-init.sh`](./mongodb-init.sh)
- Data is persisted in a named Docker volume `mongodb_data`.

## License

[MIT](./LICENSE)
