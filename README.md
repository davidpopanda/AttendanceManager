# Attendance Manager

## Package Project

_The packaged java is outputted to default directory in `/target`_\
`maven package`

## Run Project

_To Run the Jar in CMD Window 11 with active profile_\
`cd C:\Users\david\Documents\PersonalProject\FullStack\AttendanceManager\target`\
`java -jar AttendanceManager-0.0.1-SNAPSHOT.jar --spring.profiles.active=2024A --spring.config.name=application-2024A`


## To Build Docker container and Run Locally

change the MySQL connection string to local mysql 
`docker compose up --build`
The image can be run as container in Docker Desktop as well
make sure the port is mapped correctly when starting the container in Docker Desktop (e.g. 8080:8080)

## To build Docker and Run on NAS

change the MySQL connection string to NAS MySQL server
`docker compose up --build`
`docker save -o image attendancemanager-server`
copy the image file to NAS docker directory
launch Container Manager in NAS DSM
create a webserver for the image in WebStation
HTTP Port: 1212
HTTPS Port: 2323

For external access, port forwarding need to be setup and can be done in DSM
Control Panel > External Access > Router Configuration
Create New Port forward, select Package portal

When changing to a new config change the below items
1. create the configuration file
2. update Dockerfile to use the new config
3. build and deploy again