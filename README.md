# JabRef Native Image Lab

This repository contains a set of minimal experiments exploring GraalVM native-image compatibility for core dependency groups used in JabRef (mainly from `jablib`).

Each branch isolates one dependency stack and tests:
- native-image compilation
- native runtime behavior
- typical failure patterns

---

## Structure

Each branch corresponds to one experiment round:

| Branch | Stack | Result |
|-------|------|--------|
| round1-jablib-core-deps | Logging (tinylog) | partial failure |
| round2-json-yaml-stack | Gson / Jackson / YAML | partial failure |
| round3-commons-stack | Commons utilities | success |
| round4-http-jsoup-stack | HTTP / JSoup | success |
| round5-lucene-search-stack | Lucene | runtime failure |
| round6-pdfbox-stack | PDFBox | runtime failure |
| round7-jgit-stack | JGit | runtime failure |

### Build Integration Experiments

| Branch | Description |
|--------|------------|
| step2c-gradlex-module-mapping | minimal native-image project migrated to JabRef Gradle module setup |

---

## How to run

Each branch is self-contained.

### 1. Checkout a branch

```bash
git checkout round7-jgit-stack
```

### 2. Build native image

```bash
./gradlew nativeCompile
```

### 3. Run binary

``` bash
./build/native/nativeCompile/hello
```