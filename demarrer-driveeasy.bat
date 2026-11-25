@echo off
setlocal
title Demarrage DriveEasy

set "ROOT=%~dp0"
set "BACKEND=%ROOT%driveeasy-backend"

where java >nul 2>&1
if errorlevel 1 (
    echo ERREUR : Java est introuvable. Installez un JDK compatible.
    pause
    exit /b 1
)

for %%S in (service-registry config-server vehicule-service client-service location-service api-gateway) do (
    if not exist "%BACKEND%\%%S\target\%%S-1.0.0.jar" (
        echo ERREUR : JAR introuvable pour %%S.
        echo Compilez d'abord le backend avec Maven.
        pause
        exit /b 1
    )
)

where docker >nul 2>&1
if errorlevel 1 (
    echo ERREUR : Docker est introuvable. Zipkin ne peut pas demarrer.
    pause
    exit /b 1
)

docker info >nul 2>&1
if not errorlevel 1 goto :dockerReady

echo Docker Desktop n'est pas demarre. Tentative de lancement...
set "DOCKER_DESKTOP=%LOCALAPPDATA%\Programs\DockerDesktop\Docker Desktop.exe"
if not exist "%DOCKER_DESKTOP%" set "DOCKER_DESKTOP=%ProgramFiles%\Docker\Docker\Docker Desktop.exe"
if not exist "%DOCKER_DESKTOP%" goto :dockerDesktopMissing

start "" "%DOCKER_DESKTOP%"
echo Attente du demarrage du moteur Docker...
for /L %%I in (1,1,60) do (
    docker info >nul 2>&1
    if not errorlevel 1 goto :dockerReady
    timeout /t 5 /nobreak >nul
)
echo ERREUR : Le moteur Docker n'est pas disponible apres 5 minutes.
echo Verifiez Docker Desktop, puis relancez ce fichier.
pause
exit /b 1

:dockerDesktopMissing
echo ERREUR : Docker Desktop est introuvable. Lancez-le manuellement puis relancez ce fichier.
pause
exit /b 1

:dockerReady
echo Demarrage de Zipkin...
docker start driveeasy-zipkin >nul 2>&1
if errorlevel 1 (
    docker compose -f "%BACKEND%\docker-compose.yml" up -d zipkin
    if errorlevel 1 (
        echo ERREUR : Zipkin n'a pas pu demarrer. Verifiez Docker.
        pause
        exit /b 1
    )
)

echo Demarrage du serveur Eureka...
call :startService "DriveEasy - Eureka Server" service-registry service-registry
call :waitUrl "http://127.0.0.1:8761/" "Eureka"

echo Demarrage du Config Server...
start "DriveEasy - Config Server" /D "%BACKEND%\config-server" cmd /k "java -jar target\config-server-1.0.0.jar --eureka.client.register-with-eureka=false --eureka.client.fetch-registry=false"
call :waitUrl "http://127.0.0.1:8888/actuator/health" "Config Server"

echo Demarrage des microservices...
call :startService "DriveEasy - Vehicule Service" vehicule-service vehicule-service
call :waitUrl "http://127.0.0.1:8081/actuator/health" "Vehicule Service"

call :startService "DriveEasy - Client Service" client-service client-service
call :waitUrl "http://127.0.0.1:8082/actuator/health" "Client Service"

call :startService "DriveEasy - Location Service" location-service location-service
call :waitUrl "http://127.0.0.1:8083/actuator/health" "Location Service"

call :startService "DriveEasy - API Gateway" api-gateway api-gateway
call :waitUrl "http://127.0.0.1:8080/actuator/health" "API Gateway"

start "" "http://localhost:9411/zipkin/"
start "" "http://localhost:8761/"

echo.
echo Zipkin : http://localhost:9411/zipkin/
echo Eureka : http://localhost:8761/
echo Services : 8081 (vehicule), 8082 (client), 8083 (location), 8080 (gateway)
echo Le Config Server fonctionne sur le port 8888 sans apparaitre dans Eureka.
echo Les fenetres des services restent ouvertes pour afficher leurs journaux.
pause
exit /b 0

:startService
start "%~1" /D "%BACKEND%\%~2" cmd /k "java -jar target\%~3-1.0.0.jar"
exit /b 0

:waitUrl
echo Attente du demarrage de %~2...
for /L %%I in (1,1,60) do (
    curl.exe --connect-timeout 2 --max-time 3 -s -o NUL "%~1" >nul 2>&1
    if not errorlevel 1 exit /b 0
    timeout /t 2 /nobreak >nul
)
echo AVERTISSEMENT : %~2 ne repond pas encore. Le demarrage continue.
exit /b 0
