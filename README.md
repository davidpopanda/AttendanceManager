# Attendance Manager

## To Update Config for New Year Classes

1. Create new application config file (e.g. application-2025A.properties)
2. Update the summary.id and range for classes
3. Update first.sunday.date
4. Add static class in ApplicationConfiguration
5. Give Church Attendance Manager READ access permission to the spreadsheet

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

change the active profile for the entrypoint in DockerFile
change the MySQL connection string to NAS MySQL server
launch docker desktop

`docker compose up --build`
`docker save -o image attendancemanager-server`
copy the image file to NAS docker directory (/docker/attendance-manager)
launch Container Manager in NAS DSM
create a webserver for the image in WebStation

1. Import the image in Container Manager
2. Run the image
3. Tick "Set up web portal via Web Station"
4. Container Port: 8080 HTTP
5. Next -> Done
6. Go to Web Station to configure the web portal... -> Okay
7. Port type: Port based
8. Update Port Number (if the web server already exist for port 1212/2323, Web Station > Web Portal > Edit the abnormal
   portal to use the new container)
   HTTP Port: 1212
   HTTPS Port: 2323
9. Create
10. Control Panel -> Router Configuration -> Port forwarding 2323 to 2323

For external access, port forwarding need to be setup and can be done in DSM
Control Panel > External Access > Router Configuration
Create New Port forward, select Package portal

Website:
http://localhost:8080/
https://192-168-50-77.pofamilysynology.direct.quickconnect.to:2323/
https://pofamily.synology.me:2323/summary-page

## When configuring for new spreadsheet,

1. create application property file for the new year
2. update all the spreadsheet link & column config
3. in Google Sheet give permission to "church-attendance-manage@appspot.gserviceaccount.com"
3. change project to new config (below session)
4. in index.html change checking of year to 20xx

## When changing to a new config change the below items

1. create the configuration file
2. update Dockerfile to use the new config
3. build and deploy again

Summary Main Page:
http://localhost:8080/
http://localhost:8080/summary-page
https://pofamily.synology.me:2323
https://pofamily.synology.me:2323/summary-page

## Expired Google Oauth Private Key

if getting this error when fetching the spreadsheet:

error: 400 Bad Request
{
"error" : "invalid_grant",
"error_description" : "Invalid JWT Signature."
}

it means the server_credentials is expired, a new one needs to be generated for the default service account
Go to Google Cloud > Identity & Access > Service Accounts > Keys > Add Key > Create New Key > Copy the content to
server_credentials.json