
#!/bin/bash
set -e

if [ -n "${POSTGRES_MULTIPLE_DATABASES:-}" ]; then
    echo "Creating multiple PostgreSQL databases..."

    for db in $(echo "$POSTGRES_MULTIPLE_DATABASES" | tr ',' ' '); do
        echo "Creating database: $db"

        psql -v ON_ERROR_STOP=1 \
            --username "$POSTGRES_USER" \
            --dbname "$POSTGRES_DB" \
            --command "CREATE DATABASE \"$db\";"
    done

    echo "All databases created successfully."
fi
