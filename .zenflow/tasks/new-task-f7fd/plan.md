# Spec and build

## Configuration
- **Artifacts Path**: {@artifacts_path} → `.zenflow/tasks/{task_id}`

---

## Agent Instructions

Ask the user questions when anything is unclear or needs their input. This includes:
- Ambiguous or incomplete requirements
- Technical decisions that affect architecture or user experience
- Trade-offs that require business context

Do not make assumptions on important decisions — get clarification first.

---

## Workflow Steps

### [x] Step: Technical Specification
<!-- chat-id: 1810c308-2898-4f60-9532-f02c9d6b950a -->

Assess the task's difficulty, as underestimating it leads to poor outcomes.
- easy: Straightforward implementation, trivial bug fix or feature
- medium: Moderate complexity, some edge cases or caveats to consider
- hard: Complex logic, many caveats, architectural considerations, or high-risk changes

Create a technical specification for the task that is appropriate for the complexity level:
- Review the existing codebase architecture and identify reusable components.
- Define the implementation approach based on established patterns in the project.
- Identify all source code files that will be created or modified.
- Define any necessary data model, API, or interface changes.
- Describe verification steps using the project's test and lint commands.

Save the output to `{@artifacts_path}/spec.md` with:
- Technical context (language, dependencies)
- Implementation approach
- Source code structure changes
- Data model / API / interface changes
- Verification approach

If the task is complex enough, create a detailed implementation plan based on `{@artifacts_path}/spec.md`:
- Break down the work into concrete tasks (incrementable, testable milestones)
- Each task should reference relevant contracts and include verification steps
- Replace the Implementation step below with the planned tasks

Rule of thumb for step size: each step should represent a coherent unit of work (e.g., implement a component, add an API endpoint, write tests for a module). Avoid steps that are too granular (single function).

Important: unit tests must be part of each implementation task, not separate tasks. Each task should implement the code and its tests together, if relevant.

Save to `{@artifacts_path}/plan.md`. If the feature is trivial and doesn't warrant this breakdown, keep the Implementation step below as is.

---

### [ ] Phase 0: Baseline native binary (PicoCli + jablib core, no heavy deps)

Set up the native-image Gradle infrastructure in the lab project and produce a working native binary for the simplest jabkit commands (`--help`, `generate-citation-keys`, `check-consistency`). This validates the build toolchain end-to-end before adding complex dependencies.

- Add `graalvmNative` Gradle block to `jabkit/build.gradle.kts` with `--no-fallback` flag
- Add `opens` directives to `module-info.java` for PicoCli annotation processing
- Create `META-INF/native-image/` directory structure with initial `reflect-config.json` and `resource-config.json`
- Create `native-image.properties` with baseline build args
- Run `nativeCompile`, fix any missing class registrations
- Create `src/nativeTest/bash/smoke_test.sh` with `--help` and `generate-citation-keys` tests
- Wire smoke test into Gradle as `nativeSmokeTest` task
- Verify: `./gradlew nativeCompile nativeSmokeTest` passes; binary < 50MB

### [ ] Phase 1: Add Jackson + SLF4J/Log4j2 metadata

Extend the native binary to support preferences parsing (Jackson) and proper logging (SLF4J/Log4j2) without reflection errors. This unblocks all jabkit commands that read configuration files.

- Run tracing agent: `./gradlew test -Pnative.agent=true`
- Review and curate generated `reflect-config.json` for Jackson and Log4j2 entries
- Add `opens` for preference model packages to Jackson in `module-info.java`
- Configure Log4j2 for native: use static config file, disable plugin discovery (`log4j2.disableJmx=true`)
- Add `resource-config.json` entries for `log4j2.xml` and `.bib` schema resources
- Verify: `preferences` command works in native binary; no reflection warnings in build output

### [ ] Phase 2: Add Lucene (search command)

Enable the `search` command in the native binary by resolving Lucene's ServiceLoader-based codec and analyzer discovery.

- Identify all `META-INF/services` entries required by Lucene via tracing agent
- Add `resource-config.json` entries for Lucene service provider files
- Register Lucene codec/format implementation classes in `reflect-config.json`
- Run `search` command smoke test against a sample `.bib` file with indexed entries
- Document any Lucene features that remain excluded (e.g., specific analyzers)
- Verify: `./gradlew nativeCompile nativeSmokeTest` including `search` test case

### [ ] Phase 3: Add JGit (local Git repository operations only)

Enable JGit-dependent jabkit functionality (e.g., `fetch` from local repo) in the native binary. Scope is limited to local-repo access only — no SSH or HTTP transports.

- Run tracing agent during integration tests that exercise JGit code paths
- Register JGit reflection entries (transport factories, config readers) in `reflect-config.json`
- Add `jni-config.json` if JGit native SSH is reachable (exclude SSH transport from native scope)
- Add `opens` for JGit-accessed jablib packages
- Smoke test: `fetch` from a local Git repo
- Document: SSH/HTTP transports are out of scope for native binary; note in `native-image.properties`
- Verify: smoke test passes; no unresolved JGit reflection errors

### [ ] Phase 4: PDFBox headless path + CI integration

Introduce a `PdfOperations` interface to decouple PDFBox from the native binary, enabling metadata-only PDF operations without AWT/image-rendering dependencies. Wire the full native build into GitHub Actions CI.

- Create `PdfOperations` interface in jablib with `readMetadata()` and `writeMetadata()` methods
- Implement `PdfBoxOperations` as the JVM-backed impl (PDFBox, behind a feature flag)
- Implement `HeadlessPdfOperations` using only PDFBox text extraction (no image rendering), registered for native
- Add `--features=HeadlessPdfFeature` substitution or conditional registration in `native-image.properties`
- Verify `pdf` command works in native binary for metadata read/write; assert no AWT class loading occurs
- Create `.github/workflows/native-image.yml` with GraalVM setup, `nativeCompile`, and `nativeSmokeTest` steps
- Gate CI job on changes to `jabkit/` or `jablib/` paths
- Verify: CI pipeline green on `main`; smoke tests cover all four phases
