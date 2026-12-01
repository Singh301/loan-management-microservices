#!/usr/bin/env sh
set -eu

TAG="${1:-1.0.0}"
USERNAME="${DOCKERHUB_USERNAME:-sudhanshu301}"
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
cd "$ROOT"

services="
discovery-server
api-gateway
auth-service
customer-service
loan-service
repayment-service
document-service
notification-service
audit-service
account-service
dashboard-service
"

mvn -B clean package -DskipTests

docker login -u "$USERNAME"

for service in $services; do
  image="$USERNAME/$service:$TAG"
  echo "Building and pushing $image"
  docker build --pull -t "$image" -f "$service/Dockerfile" .
  docker push "$image"
done
