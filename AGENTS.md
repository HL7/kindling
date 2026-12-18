# Agent Instructions for Kindling

## Project Overview

Kindling is the core publishing engine for the HL7 FHIR specification. It parses FHIR definitions from source files, validates them, and generates the published specification output (HTML, XML, JSON, Turtle). The JAR produced here is consumed by the [FHIR Publisher](https://github.com/HL7/fhir).

This is **not** a general-purpose FHIR library — that lives at [org.hl7.fhir.core](https://github.com/hapifhir/org.hl7.fhir.core). Kindling is specifically for building the FHIR specification itself.

## Build Commands

```shell
# Full build
mvn clean install

# Skip tests
mvn clean install -DskipTests

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=XMLUtilTest

# Run a single test method
mvn test -Dtest=XMLUtilTest#testMethodName

# OWASP dependency vulnerability check
mvn install -P OWASP_CHECK

# Deploy snapshot (CI only — requires GPG keys + Sonatype credentials)
mvn deploy -Dmaven.test.skip -DdeployToMavenCentral
```

Java 17 is required. The build uses `-Xmx3072m` heap in CI.

## Architecture

### Publishing Pipeline

The main entry point is `org.hl7.fhir.tools.publisher.Publisher`. The pipeline flows:

1. **Parse** — `SourceParser` and friends read FHIR definitions from source files (spreadsheets, XML, etc.) into the internal model
2. **Model** — `Definitions` is the master container holding all parsed resources, types, bindings, profiles, and value sets
3. **Validate** — Validation classes check parsed definitions for correctness
4. **Generate** — `XmlSpecGenerator`, `JsonSpecGenerator`, `SchematronGenerator`, `ProfileGenerator`, etc. produce the published spec output
5. **Publish** — `PageProcessor` generates HTML pages; `IgPublisher` handles implementation guides

### Package Structure

- `org.hl7.fhir.definitions.model` — Core domain models (`Definitions`, `ResourceDefn`, `ElementDefn`, `TypeRef`, `BindingSpecification`, etc.)
- `org.hl7.fhir.definitions.parsers` — Source file parsers, including spreadsheet loaders
- `org.hl7.fhir.definitions.generators.specification` — Spec output generators (XML, JSON, Schematron, HTML tables)
- `org.hl7.fhir.definitions.validation` — Definition validators
- `org.hl7.fhir.definitions.uml` — UML diagram model
- `org.hl7.fhir.tools.publisher` — Publishing engine, page processing, and resource loaders (`ExtensionsLoader`, `UTGLoader`, `DICOMLoader`)
- `org.hl7.fhir.tools.converters` — Format converters and version-specific fixers (DSTU2/DSTU3/R4B/R5)
- `org.hl7.fhir.tools.site` — Website maintenance and release management tools
- `org.hl7.fhir.rdf` — RDF/semantic web utilities

### Key Dependencies

- **org.hl7.fhir.core** (`fhirCoreVersion` property in pom.xml) — the FHIR core library; version changes here ripple through the entire build
- **HAPI FHIR** — base FHIR infrastructure
- **Apache Jena** — RDF processing
- **Apache POI** — spreadsheet parsing
- **Lombok** — annotation processing (used sparingly)

## Coding Conventions

### Style

- Model classes are simple POJOs with manual getters/setters. Lombok `@Getter`/`@Setter` is used only on selected fields in some classes — don't apply it broadly.
- Fields use camelCase. Constants use UPPER_SNAKE_CASE.
- Methods throw checked exceptions with descriptive messages, commonly `Exception` or `FHIRException`.

### File I/O

- Use `Utilities.path()` for constructing cross-platform file paths.
- Use `CSFile` / `CSFileInputStream` wrappers for file operations (they handle cross-system concerns).
- Use Apache Commons `IOUtils` for stream operations.

### Collections

The codebase uses `HashMap`, `ArrayList`, `LinkedHashMap`, and `HashSet` extensively. Model container fields in `Definitions` are typically initialized inline.

### Error Handling

Throw early with context-rich messages. Errors are text-based — no error code system. Example:
```java
throw new Exception("Broken ValueSet reference " + bs.getReference());
```

### License Headers

All source files carry the HL7 BSD license header. Preserve it in new files.
