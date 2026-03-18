# Technical Specification: GraalVM Native-Image Support for JabRef (JabKit-first)

## Complexity Assessment

**Hard.** This task spans multiple subsystems (Gradle build, JPMS, GraalVM native-image toolchain, third-party library compatibility), requires deep understanding of JabRef's dependency graph, and the failure surface is wide (reflection, dynamic class loading, JNI, AWT). No large rewrites, but significant configuration infrastructure must be built incrementally.

---

## Technical Context

### Language & Toolchain
- **Java 21** (JabRef main codebase target)
- **Gradle 8.x** with Kotlin DSL (`build.gradle.kts`)
- **GraalVM native-image** via `org.graalvm.buildtools.native` plugin (v0.11.1 already present in lab project)
- **Java Platform Module System (JPMS)** — all modules have `module-info.java`
- **PicoCli** — argument parsing in `jabkit`

### JabRef Module Structure (relevant subset)
```
jabref/
├── jablib/          ← core library (BibTeX parsing, search, metadata, fetchers)
├── jabkit/          ← CLI tool (PicoCli-based, depends on jablib)
├── jabgui/          ← GUI (JavaFX, AWT — out of scope for native image)
└── jabsrv/          ← HTTP server (out of scope initially)
```

### Key Dependencies and Their Native-Image Status

| Dependency | Usage | Native-Image Status | Mitigation Strategy |
|---|---|---|---|
| **PicoCli** | CLI argument parsing (jabkit) | ✅ Officially supported, ships GraalVM metadata | None needed |
| **Apache Lucene** | Full-text search index | ⚠️ Dynamic class loading via `ServiceLoader` and `Class.forName` | Tracing agent + manual reflection JSON; consider excluding search initially |
| **Eclipse JGit** | Git-based bibliography sync | ⚠️ Reflection-heavy SSH/transport layer | Tracing agent + partial JGit scope (read-only, local only) |
| **Apache PDFBox** | PDF metadata read/write | ❌ AWT dependency (`java.desktop` module), JNI font rendering | Isolate behind interface; use headless-only subset or exclude PDF commands from native binary |
| **SLF4J + Log4j2** | Logging | ⚠️ Plugin loading via reflection | Use `log4j2-core` without plugins, or switch to `log4j2-to-jul` bridge |
| **Jackson** | JSON/YAML parsing (study.yml, preferences) | ⚠️ Reflection for type mapping | Jackson GraalVM metadata module or explicit reflection config |
| **Apache Commons** (IO, Lang3, etc.) | Utilities | ✅ Mostly safe | Minimal config usually sufficient |
| **H2 / MariaDB Connector** | SQL storage | ⚠️ JDBC driver loading | Register JDBC drivers explicitly |

---

## Observed Failure Patterns (from prior experiments)

### 1. Dynamic Class Loading (Lucene)
- **Root cause**: Lucene uses `ServiceLoader` and `Class.forName()` to discover codec implementations, postings formats, and analyzers at runtime.
- **Symptoms**: `ClassNotFoundException`, `ServiceConfigurationError` at native image startup.
- **Mitigation**: (a) Use GraalVM tracing agent to capture all loaded classes during test runs; (b) register `META-INF/services` entries as resources; (c) register discovered service implementations explicitly in reflection config.

### 2. Reflection-Based Configuration (JGit)
- **Root cause**: JGit uses reflection to configure SSH providers (Apache MINA/JSch), transport factories, and credential handlers.
- **Symptoms**: `NullPointerException` or `ClassNotFoundException` at runtime during Git operations.
- **Mitigation**: (a) Tracing agent during integration tests that exercise Git paths; (b) limit initial scope to local-repo operations only (no SSH/HTTP transport); (c) provide `reflect-config.json` for JGit core classes.

### 3. Native/AWT Dependencies (PDFBox)
- **Root cause**: PDFBox links to `java.desktop` (AWT/Swing) for font rendering and image handling. The `java.desktop` module is partially supported in native image (macOS/Windows) but unreliable on Linux ARM; it introduces large binary size and JNI complexity.
- **Symptoms**: `NoSuchFieldError` in Java2D classes, JNI library allocation failures at runtime.
- **Mitigation**: (a) Introduce a `PdfOperations` interface in jablib; (b) put PDFBox behind a Gradle feature flag or separate module; (c) for JabKit native binary, exclude PDF-related commands or use a stripped headless path that avoids image rendering.

---

## Implementation Approach

### Core Principle: Incremental Scoping

Build native-image support in layers. Each layer produces a **runnable and testable native binary**. Dependencies are added one group at a time, with a passing smoke test gate before proceeding.

```
Layer 0: jabkit + PicoCli only (no jablib)         → hello-world CLI smoke test
Layer 1: jabkit + jablib (no Lucene/JGit/PDFBox)   → parse .bib, generate keys, check consistency
Layer 2: Add Lucene (search command)               → search in .bib library
Layer 3: Add JGit (git-based sync)                 → read local Git repo
Layer 4: Add PDFBox (pdf command)                  → headless metadata only
```

Each layer maps to a **Gradle subproject** or **build variant** in the lab, and eventually a native-image profile in the real JabRef Gradle build.

### GraalVM Metadata Infrastructure

```
jabkit/
└── src/
    └── main/
        └── resources/
            └── META-INF/
                └── native-image/
                    └── org.jabref/jabkit/
                        ├── reflect-config.json        ← reflection registrations
                        ├── resource-config.json       ← bundled resources (e.g., .bib schemas)
                        ├── proxy-config.json          ← dynamic proxy registrations
                        ├── jni-config.json            ← JNI registrations (JGit SSH, PDFBox)
                        └── native-image.properties    ← build flags (--enable-url-protocols, etc.)
```

Per-dependency configs are split into subdirectories and composed via `native-image.properties` includes, making it easy to isolate and debug one dependency's config at a time.

### Tracing Agent Workflow

The GraalVM tracing agent (`-agentlib:native-image-agent`) is used during test execution to auto-generate configuration:

```bash
# Run tests with tracing agent
./gradlew :jabkit:test \
  -Pnative.agent=true \
  -Dagent.output.dir=src/main/resources/META-INF/native-image/generated
```

Generated configs are reviewed, curated, and committed under `src/main/resources/META-INF/native-image/`. This creates an auditable, version-controlled metadata baseline.

### Gradle Build Integration

```kotlin
// jabkit/build.gradle.kts
plugins {
    id("org.graalvm.buildtools.native") version "0.11.1"
}

graalvmNative {
    binaries {
        named("main") {
            imageName.set("jabkit")
            mainClass.set("org.jabref.jabkit.Main")
            buildArgs.addAll(
                "--no-fallback",
                "-H:+ReportExceptionStackTraces",
                "--initialize-at-build-time=org.slf4j",
                "-H:ResourceConfigurationFiles={{projectDir}}/src/main/resources/META-INF/native-image/org.jabref/jabkit/resource-config.json"
            )
        }
    }
    agent {
        defaultMode.set("standard")
        enabled.set(System.getProperty("native.agent") == "true")
    }
    testSupport {
        enabled.set(false)  // native tests are separate (smoke tests only)
    }
}
```

### Module System Considerations

- `module-info.java` must `opens` packages that are accessed reflectively (e.g., Jackson-mapped preference classes, PicoCli-annotated command classes)
- `requires` declarations must cover all transitive native-image metadata modules
- GraalVM native-image respects JPMS `opens`/`exports`; modules that are not `open` must be explicitly registered in `reflect-config.json`

```java
// jabkit/src/main/java/module-info.java (additions needed)
module org.jabref.jabkit {
    requires org.jabref.jablib;
    requires info.picocli;
    opens org.jabref.jabkit to info.picocli;           // PicoCli annotation processing
    opens org.jabref.jabkit.preferences to com.fasterxml.jackson.databind;  // Jackson deserialization
}
```

---

## Key Technical Risks and Mitigations

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Lucene codec discovery fails at runtime | High | Medium | ServiceLoader resource config + tracing agent; scope to basic search initially |
| JGit SSH transport incompatible | High | Low | Limit Layer 3 to local-only Git ops; document SSH as out-of-scope |
| PDFBox AWT crash on Linux CI | High | Medium | Exclude PDF commands from native binary in Layer 0–3; add headless-only path |
| Log4j2 plugin discovery fails | Medium | High | Use `log4j2-to-jul` bridge (no plugins) or `log4j2` with `--initialize-at-build-time` and static config |
| Jackson reflection on preferences model | Medium | Medium | Jackson GraalVM metadata module (`jackson-module-afterburner` disabled, use `jackson-databind-native`) |
| Module `opens` directives missing | Medium | High | Run `--enable-url-protocols=https` and `-H:+PrintAnalysisCallTree` to surface missing opens |
| CI build time (native image can take 5–15 min) | High | Low | Gate native builds on a separate CI profile; use `--quick-build` for dev iteration |
| Binary size bloat from unused modules | Low | Low | Use `--exclude-config` and module graph analysis to trim unused classes |

---

## Smoke Test Structure

Native execution correctness is validated through **smoke tests** (not unit tests), because JUnit cannot run inside a native image binary in the standard workflow.

### Recommended Approach: Shell-Based Smoke Tests

```bash
# jabkit/src/nativeTest/bash/smoke_test.sh
#!/bin/bash
set -euo pipefail

JABKIT=./build/native/nativeCompile/jabkit
BIB=src/nativeTest/resources/test.bib

# Test 1: help output
"$JABKIT" --help | grep -q "jabkit"
echo "PASS: --help"

# Test 2: generate citation keys
"$JABKIT" generate-citation-keys --input "$BIB" --output /tmp/out.bib
echo "PASS: generate-citation-keys"

# Test 3: check consistency
"$JABKIT" check-consistency "$BIB"
echo "PASS: check-consistency"
```

These are wired into Gradle as an `Exec` task that depends on `nativeCompile`:

```kotlin
tasks.register<Exec>("nativeSmokeTest") {
    dependsOn("nativeCompile")
    commandLine("bash", "src/nativeTest/bash/smoke_test.sh")
    group = "verification"
}
```

### CI Integration

```yaml
# .github/workflows/native-image.yml
jobs:
  native-smoke:
    runs-on: ubuntu-latest
    steps:
      - uses: graalvm/setup-graalvm@v1
        with:
          java-version: '21'
          distribution: 'graalvm-community'
          native-image: true
      - run: ./gradlew :jabkit:nativeCompile
      - run: ./gradlew :jabkit:nativeSmokeTest
```

The CI job runs only on `main` branch pushes and pull requests touching `jabkit/` or `jablib/` to avoid excessive build times.

---

## Source Code Structure Changes

### Lab Project (`jabref-native-lab`) — Current & Planned

```
jabref-native-lab/
├── build.gradle.kts                              ← already has native plugin
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── org/example/HelloWorld.java       ← Layer 0 baseline
│       └── resources/
│           └── META-INF/
│               └── native-image/                 ← to be created
│                   ├── reflect-config.json
│                   └── resource-config.json
└── src/nativeTest/                               ← to be created
    ├── bash/smoke_test.sh
    └── resources/test.bib
```

### Real JabRef Project — Files to Create/Modify

| File | Action | Purpose |
|---|---|---|
| `jabkit/build.gradle.kts` | Modify | Add `graalvmNative` block with build args |
| `jabkit/src/main/java/module-info.java` | Modify | Add `opens` directives for reflection |
| `jabkit/src/main/resources/META-INF/native-image/org.jabref/jabkit/reflect-config.json` | Create | Reflection registrations |
| `jabkit/src/main/resources/META-INF/native-image/org.jabref/jabkit/resource-config.json` | Create | Resource inclusions |
| `jabkit/src/main/resources/META-INF/native-image/org.jabref/jabkit/native-image.properties` | Create | Build flags |
| `jabkit/src/nativeTest/bash/smoke_test.sh` | Create | Native smoke tests |
| `jablib/build.gradle.kts` | Modify | Add tracing agent support |
| `jablib/src/main/java/module-info.java` | Modify | Add `opens` for Jackson/reflection |
| `jablib/src/main/resources/META-INF/native-image/org.jabref/jablib/reflect-config.json` | Create | jablib-specific reflection config |
| `jablib/src/main/java/org/jabref/logic/pdf/PdfOperations.java` | Create | Interface to decouple PDFBox |
| `.github/workflows/native-image.yml` | Create | CI workflow for native builds |
| `gradle/native-image.gradle.kts` (convention plugin) | Create | Shared native-image Gradle conventions |

---

## Verification Approach

1. **JVM tests** (existing): `./gradlew :jabkit:test :jablib:test` — must remain green throughout
2. **Native compile**: `./gradlew :jabkit:nativeCompile` — must succeed without fallback image
3. **Smoke tests**: `./gradlew :jabkit:nativeSmokeTest` — basic command execution in native binary
4. **Tracing agent run**: `./gradlew :jabkit:test -Pnative.agent=true` — regenerate metadata baseline
5. **Binary size check**: `ls -lh build/native/nativeCompile/jabkit` — track size across layers
6. **Startup time benchmark**: `time ./jabkit --help` — track startup regression

---

## Incremental Phase Summary

| Phase | Scope | Deliverable | Success Criteria |
|---|---|---|---|
| **0** | PicoCli + jablib core (no heavy deps) | Native binary: `--help`, `generate-citation-keys` | Smoke tests pass, binary < 50MB |
| **1** | Add Jackson + SLF4J + Log4j2 | Preferences parsing in native | No reflection errors in smoke test |
| **2** | Add Lucene (search command) | `search` command in native | ServiceLoader resolved, search returns results |
| **3** | Add JGit (local Git only) | `fetch` from local repo in native | No JGit reflection failures |
| **4** | Add PDFBox headless path | `pdf` metadata read/write (no rendering) | No AWT crash; image rendering explicitly disabled |
