param(
    [string]$Tag = "1.0.0",
    [string]$Username = "sudhanshu301"
)

$ErrorActionPreference = "Stop"

$services = @(
    "discovery-server",
    "api-gateway",
    "auth-service",
    "customer-service",
    "loan-service",
    "repayment-service",
    "document-service",
    "notification-service",
    "audit-service",
    "account-service",
    "dashboard-service"
)

$repositoryRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Push-Location $repositoryRoot

try {
    mvn -B clean package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        throw "Maven package failed."
    }

    docker login -u $Username
    if ($LASTEXITCODE -ne 0) {
        throw "Docker Hub login failed."
    }

    foreach ($service in $services) {
        $image = "$Username/$service`:$Tag"
        Write-Host "Building and pushing $image"
        docker build --pull -t $image -f "$service/Dockerfile" .
        if ($LASTEXITCODE -ne 0) {
            throw "Docker build failed for $service."
        }
        docker push $image
        if ($LASTEXITCODE -ne 0) {
            throw "Docker push failed for $service."
        }
    }
}
finally {
    Pop-Location
}
