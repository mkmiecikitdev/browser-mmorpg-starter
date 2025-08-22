#!/bin/bash
set -euo pipefail

echo "⏳ Waiting for MongoDB to accept connections..."

# Wait until mongod responds
until mongosh --quiet --eval "db.adminCommand('ping')" >/dev/null 2>&1; do
  sleep 2
done

echo "✅ MongoDB is up. Initializing database: $MONGO_DB with user: $MONGO_USER"

# Run MongoDB commands
mongosh -u "$MONGODB_INITDB_ROOT_USERNAME" -p "$MONGODB_INITDB_ROOT_PASSWORD" admin <<EOF
    use $MONGO_DB;
    db.createUser({
        user: "$MONGO_USER",
        pwd: "$MONGO_PASS",
        roles: [ { role: "readWrite", db: "$MONGO_DB" } ]
    });
    db.createCollection("init");
EOF