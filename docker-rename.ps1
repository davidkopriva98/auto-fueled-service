$containers = docker ps -a --format '{{.Names}}' | Where-Object { $_ -like "dev-service-run-*" }
foreach ($container in $containers)
{
    # Print old name
    Write-Output "Renaming $container ..."

    # Rename container
    docker rename $container "service"

    # Print new name
    Write-Output "New name: service"
}