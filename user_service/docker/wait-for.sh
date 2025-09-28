#!/usr/bin/env bash
set -e

hostport="$1"
shift

host="${hostport%%:*}"
port="${hostport##*:}"

# wait until TCP port is open
until (echo > /dev/tcp/$host/$port) >/dev/null 2>&1; do
  >&2 echo "Waiting for $host:$port..."
  sleep 1
done

>&2 echo "$host:$port is available - running command"
exec "$@"
