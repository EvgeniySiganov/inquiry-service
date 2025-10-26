# About project:

General information
Inquiry service (further IS) holds data about all inbound inquiries of will to buy any available product or get in touch with marketing department for getting more information about available products. Inquiry itself is a main artifact for sales and marketing departments.

Inquiry may initiated via Webpage or via Telegram (direct message to manager). In case of Webpage, an inquiry should be set to the system automatically via integration between Webpage and CRM. In case of Telegram, an inquiry should be set to the system manually by a responsible manager, to the system via CRM GUI.

Main operable entities: Product, Source. All of them build domain area called Inquiry. Source holds information about a place where the inquiry came from. Currently only next sources are supported: Webapp, Telegram, Youtube. Every inquiry has a reference to Product that should be obtained via Product Service

Tech stack

Java 11
Gradle
Spring Boot
Liquibase
PostgreSQL
Non blocking I/O (WEB Flux)

# First download

1. Download from the GitHub https://github.com/iPrody/iPrody-Devs-Gr0000000022-inquiry-service
2. Rebuild gradle dependencies 
3. Add to configuration of IntellijIdea VM Options: -Dspring.profiles.active=dev;
4. Install docker (desktop version for Win or Mac)
5. Launch the local file compose for upping the db or by idea or by the terminal `docker-compose -f docker-compose.yml up`

#Testing of endpoints:



# Local launching:

## Type 1, backend service and environment in docker

1. Build docker image from the root: `docker build -t build/libs/inquiry-service-0.0.1-SNAPSHOT.jar`  
2. Run in the root `docker-compose up`
3. Install the cert
4. Go to Swagger - `https://localhost:18443/webjars/swagger-ui/index.html` 

## Type 2, backend launch locally, but environment in the docker

1. Run in the root `docker-compose -f docker-compose.yml up`
2. Set VM Options: -Dspring.profiles.active=dev
3. Launch backend service
4. Install the cert
5. Go to Swagger - `https://localhost:18443/webjars/swagger-ui/index.html`

# Checking locally all test in the module iPrody-Devs-Gr0000000022-inquiry-service
1. ...

