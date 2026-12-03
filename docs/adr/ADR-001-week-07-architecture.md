# ADR-001: Extract a Visit-specific service boundary

- Status: Proposed; implementation on `week07-architecture`, pending PR review
- Date: 2026-12-03
- Related work: [Week 7 architecture issue #11](https://github.com/CS-UniversityOfGalway-Teaching/ct417-software-engineering-iii-petclinic-engineering-project-ronankenny17/issues/11), [CR-01 issue #2](https://github.com/CS-UniversityOfGalway-Teaching/ct417-software-engineering-iii-petclinic-engineering-project-ronankenny17/issues/2)

## Context

On accepted `main` at `a6b0efa`, all six REST controllers depend on the broad `ClinicService`, which exposes Pet, Visit, Vet, Owner, PetType and Specialty operations. `ClinicServiceImpl` depends on six repositories and owns transaction and cache concerns.

`VisitRestController` uses only Visit operations; `VetRestController` uses Vet operations on the same facade. The Visit methods delegate to `VisitRepository`. `findVisitsByPetId` has no production caller, but is covered by the shared ClinicService tests. Visit-related behavior is also covered by `VisitRestControllerTests` and `AbstractClinicServiceTests`.

The configured profiles are `hsqldb,spring-data-jpa`. The Visit and Vet models currently have no relationship to one another; CR-01 is change pressure, not a requirement to add that relationship or assignment behavior in this checkpoint.

## Decision

Create a focused `VisitService`/`VisitServiceImpl` boundary containing the existing Visit operations, including `findVisitsByPetId`. Inject `VisitService` into `VisitRestController`, remove the Visit operations and `VisitRepository` dependency from `ClinicService` and `ClinicServiceImpl`, and leave the other controllers and their service dependencies unchanged.

This is a single in-process Spring boundary. It does not change REST paths, request/response behavior, authorization, persistence schema, or add Visit-to-Vet behavior. Capture the before-request baseline before changing source.

## Alternatives considered

1. **Keep the existing `ClinicService` boundary.** This avoids new wiring and preserves the single controller entry point, but leaves the Visit controller coupled to a contract spanning six areas and keeps Visit persistence inside the broad implementation.
2. **Extract a focused Visit service (chosen).** This narrows the Visit controller's contract and moves Visit persistence responsibility out of the broad facade. It adds a service bean and requires moving Visit test coverage rather than retaining duplicate pass-through methods.
3. **Introduce a combined Visit/Vet coordinator now.** This could become relevant when assignment behavior is implemented, but would introduce cross-domain dependencies before the accepted requirement and its API/persistence contract are being implemented.

## Consequences

`VisitRestController` now depends only on Visit operations. The broad `ClinicService` interface no longer exposes Visit operations, and `ClinicServiceImpl` no longer depends on `VisitRepository`. Other controllers retain their existing dependencies.

The change adds a Spring service interface/implementation and wiring. The existing Visit controller test now mocks `VisitService`; the shared service integration tests exercise Visit operations through it under the JPA, JDBC and Spring Data JPA profiles. `findVisitsByPetId` has no production caller, so retaining it in the new module preserves its existing tested capability without keeping it on the broad facade. A future Visit/Vet assignment decision may introduce a Vet dependency into a Visit-focused module and must be justified separately.

The before/after controller-test comparison is unchanged: `VisitRestControllerTests.testGetVisitSuccess` passed under JDK 11 with HTTP 200, JSON content type, id `2`, and description `rabies shot` for the same owner-admin test context and fixture. The focused Visit/controller and service-profile tests passed (109 tests); `./mvnw --batch-mode clean verify` passed all 169 tests with no failures, errors or skips. This test is not a live HTTP response against persisted data. The live request remains unavailable: the first launch used Java 7 and failed; after selecting the installed JDK 11, the debugger reported a session start but the application was no longer active when the request was attempted. This limitation is recorded in the Week 7 issue and PR evidence.
