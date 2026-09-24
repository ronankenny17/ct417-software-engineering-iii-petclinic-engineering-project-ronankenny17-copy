# Week 2 — Inherited System Audit

- Ronan Kenny 23404724

## Baseline
- Repository: assigned Classroom50 PetClinic repository / inherited project from the CT417 teaching template
- Runtime: mvn , java 11 
- Build/test state: builds and tests run successfully

## Request traced
- Request:  curl --include http://localhost:9966/petclinic/api/visits
- Controller: VisitRestController#getAllVisits
- Service contract: ClinicService#findAllVisits
- Service implementation: ClinicServiceImpl#findAllVisits
- Repository: VisitRepository#findAll

## Behavioural evidence
- Relevant test: VisitRestControllerTests#testGetAllVisitsSuccess
- What this test supports: The controller returns status code 200 and JSON data for the visits collection when the mocked service returns visit objects.
- What it does not establish: Live persistence correctness or every possible visit scenario

## Repository orientation
- Build definition: Mvn project with srping boot and java 11 
- Runtime configuration: mvn uses application.properties file
- REST code: uses Spring boot framework and is found in src/main/java/rest 
- Tests: live in src/test/java/rest
- Inherited CI: inherits a .travis.yaml file from a legacy ci setup

## Initial engineering observations
- Observation: the port sets its own port number instead of using the standard 8080 
  - Evidence: in application.properties "server.port=9966"
- Observation: the tests use a mocked service instead of interacting with a real DB
  - Evidence: uses @MockBean for the ClinicService class
