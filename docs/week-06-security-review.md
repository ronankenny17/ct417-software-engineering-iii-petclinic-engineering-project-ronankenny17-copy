# Week 6 — Security Review

## Scope

- Revision reviewed: `47008a78a7e593dbbd41073280f9979b68bf2c88` (`week06-security-review`, initial PR run).
- Runtime/deployment assumption: local CT417 PetClinic container using the checked-in defaults; public exposure has not been established.
- Source scope: Java application source and inherited Spring Security configuration.
- Image/component scope: `ct417-petclinic:week-06`, built from the verified JDK 11 Maven artifact.
- Explicit exclusions: runtime attack testing, broad dependency upgrades, API changes, and deployment beyond the local CT417 environment.

## Security workflow

- Workflow: [Security Review run](https://github.com/CS-UniversityOfGalway-Teaching/ct417-software-engineering-iii-petclinic-engineering-project-ronankenny17/actions/runs/47170764507) on the initial PR revision.
- SAST tool/version: Semgrep `1.176.0`, Java Community rules `p/java`.
- Image tool/version: Trivy `0.74.0`.
- Initial results: Semgrep scanned 82 tracked Java files with 60 rules and reported 0 findings. Trivy reported 141 JAR findings (107 HIGH, 34 CRITICAL); the Ubuntu 22.04 image layer had 0 findings.
- Build and existing CI: [CI run](https://github.com/CS-UniversityOfGalway-Teaching/ct417-software-engineering-iii-petclinic-engineering-project-ronankenny17/actions/runs/47170763886) succeeded; Maven reported 169 tests, 0 failures, 0 errors, and 0 skipped.
- What success establishes: the configured tools and build completed successfully on the recorded revision.
- What it does not establish: that no weaknesses exist, that scanner matches are exploitable, or that deployment exposure is safe.

## Inherited security configuration

- Selected configuration: `DisableSecurityConfig` under the checked-in default.
- Evidence: [`application.properties`](../src/main/resources/application.properties) sets `petclinic.security.enable=false`. [`DisableSecurityConfig`](../src/main/java/org/springframework/samples/petclinic/security/DisableSecurityConfig.java) matches `false` and permits all requests while disabling CSRF. [`BasicAuthenticationConfig`](../src/main/java/org/springframework/samples/petclinic/security/BasicAuthenticationConfig.java) matches `true`, so its JDBC authentication and method-level security are inactive by default.
- Context: the repository defaults to the local `hsqldb,spring-data-jpa` profiles. The default configuration does not require authentication. The local-only assumption has not been shown to apply to a publicly exposed deployment.
- Human/contextual observation: if this default configuration is publicly reachable, REST requests are unauthenticated. That is a deployment-dependent access-control risk, not a Trivy finding; external reachability and deployment overrides remain unknown.
- Decision: accept for the explicitly local CT417 demo context; mitigate by requiring an appropriate security configuration before public deployment. No application behavior was changed in this review.

## Finding / observation: HSQLDB CVE-2022-41853

- Source or tool: Trivy image scan; packaged `hsqldb-2.4.1.jar`. The declared runtime dependency is in [`pom.xml`](../pom.xml); the resolved version is managed by the Spring Boot `2.1.5.RELEASE` parent.
- Exact evidence: Trivy classified CVE-2022-41853 as CRITICAL for HSQLDB `2.4.1`; its report lists `2.7.1` as a fixed version. The reviewed source uses the default `spring-data-jpa` profile and no raw SQL execution path using `Statement` or `PreparedStatement` with attacker-controlled SQL was identified.
- Classification: component advisory match; the vulnerable use condition was not confirmed in the reviewed application.
- Exposure / reachability: the REST service is exposed on its application port; the database is the local HSQLDB runtime, not a separately published service. The advisory requires untrusted SQL to reach an affected SQL execution API, and no such input path was identified in the application source reviewed.
- Risk / context: if untrusted SQL reaches HSQLDB through an affected API, the advisory describes potential remote code execution. The default unauthenticated REST configuration increases the importance of understanding input paths, but does not itself establish that this HSQLDB condition is reachable.
- Uncertainty: external runtime configuration or code outside the reviewed application could change the data-access path. The scan establishes the component/version match, not exploitability.
- Decision: Defer / not confirmed applicable.
- Rationale: no reachable untrusted-SQL path was evidenced. A component upgrade in this legacy Spring Boot baseline has compatibility and regression risk and is not justified solely by the scanner count.
- Action: no dependency or application-code change in this bounded review.
- Retest: not applicable because no remediation was made.

## Review limitations

The zero Semgrep findings mean only that the configured 60 rules reported no matches in the scanned 82 tracked Java files; they do not prove the absence of weaknesses. Trivy's 141 component findings remain scanner evidence and are not individually confirmed vulnerabilities. The selected HSQLDB item is one bounded example for investigation; the remaining scanner output is not treated as an instruction to mass-upgrade dependencies.
