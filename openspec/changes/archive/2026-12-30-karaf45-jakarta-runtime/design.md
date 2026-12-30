## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### cxf-jaxrs-application-manager

**API Surface:**

- `src/main/java/hu/blackbelt/jaxrs/CxfServerManager.java: public void startApplication(final Long applicationId, final Application application, final Bundle registeringBundle, final List<Object> providers)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public class BundleDelegatingClassLoader extends ClassLoader`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public Bundle getBundle()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public void bundleChanged(BundleEvent event)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Object load(ClassLoader cl, Bus b)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Extension cloneNoObject()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public class CxfOsgiActivator implements BundleActivator`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void start(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void stop(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void removedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void modifiedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public HttpService addingService(ServiceReference<HttpService> reference)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: public void updated(Dictionary properties) throws ConfigurationException`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public class CxfServerManagerTest`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void setUp() throws Exception`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bus getBus()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void tearDown()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleThatRegisteredTheApplication()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void keepsBundleOnRestart()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Map<String, Object> getProperties()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public String get()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bundle getBundle()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`


**Files changed:** 27

- `AGENTS.md`

- `CHANGELOG.md`

- `README.md`

- `examples/echo/Echo.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/application-management/spec.md`

- `.../specs/cxf-server/spec.md`

- `.../specs/providers/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../hu/blackbelt/jaxrs/ApplicationManager.java`

- `.../java/hu/blackbelt/jaxrs/ApplicationStore.java`

- `.../java/hu/blackbelt/jaxrs/CxfServerManager.java`

- `.../java/hu/blackbelt/jaxrs/ServerManager.java`

- `.../hu/blackbelt/jaxrs/SharedProviderStore.java`

- `.../jaxrs/application/BasicApplication.java`

- `.../jaxrs/osgi/BundleDelegatingClassLoader.java`


### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`


### java-embedded-compiler


**Files changed:** 22

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `java-embedded-compiler-ecj/pom.xml`

- `.../compiler/ecj/EclipseCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `java-embedded-compiler-jdt/pom.xml`

- `.../api/filemanager/JdtCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`


### osgi-email


**Files changed:** 14

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`

- `.../specs/karaf-features/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-email-itest/pom.xml`

- `.../src/test/resources/test-features.xml`

- `osgi-email-karaf-features/pom.xml`

- `.../src/main/feature/feature.xml`

- `pom.xml`



## Module: judo-zeta

### Module Architecture (from AGENTS.md)

# judo-zeta — module agent doctrine

## Module purpose

`judo-zeta` is the estate's **annotated-Java engine for EMF model validation and
model-to-model transformation** — the Java-native replacement for the Epsilon
scripting layer (EVL for constraints, ETL for transformations) that the JUDO
toolchain was originally built on. It knows nothing about JUDO's metamodels: it
is a standalone framework over plain EMF, and every metamodel plugs *itself* in.

**How a metamodel plugs in.** The seam is `hu.blackbelt.judo.zeta.common.ModelProvider`,
a small interface a metamodel implements to expose traversal — `getAllContents(ResourceSet, Class<T>)`
plus optional `getName` / type-name hooks used for message interpolation.
`models/judo-meta-asm` supplies `AsmModelProvider`, which delegates
`getAllContents` straight to `AsmUtils.all(type)`; `judo-meta-psm`, `judo-meta-ui`,
`judo-meta-rdbms`, `judo-meta-liquibase`, `judo-meta-script` and `judo-meta-keycloak`
each supply the same shape. That one interface is what lets one engine drive
every metamodel without the engine depending on any of them.

**What the validation framework contributes.** Rules stop being `.evl` script text
and become annotated Java on ordinary classes: `@ValidationContext` marks the
holder, `@Constraint` declares an error-severity rule, `@Critique` a
warning-severity one, `@Guard` short-circuits a rule, `@Satisfies` declares a
dependency on another rule so ordering is derived rather than hand-written,
`@Cached` memoises an expensive computation, `@ExtensionMethod` adds a helper
callable from rule bodies, and `@PreValidation` / `@PostValidation` hook the run.
Per metamodel a `ValidationRegistry` is built and the rule-bearing classes are
`register(...)`ed into it — that registry, plus the metamodel's `ModelProvider`,
is handed to a `ValidationExecutor` which walks the elements and returns
`ValidationResult`s carrying a `Severity`. `models/judo-meta-asm`'s
`AsmValidator.validateAsm(...)` is the canonical wiring to copy. The payoff over
Epsilon is measurable: the executor switches to a work-stealing `ForkJoinPool`
once the element count reaches `PARALLEL_THRESHOLD` (5000), chunking at 100, and
`@Cached` + `@Satisfies` let it skip recomputation and derive ordering instead of
re-evaluating scripts.

**What the transformation framework contributes.** The same idea for
model-to-model work: `@TransformRule` classes with `@Transform` / `@To` mappings,
`@Lazy`, `@Abstract`, `@Primary`, `@Greedy`, `@ActivityBased`, `@Extends`,
`@Guard`, `@Detached`, `@PreExecution` / `@PostExecution`, executed by
`TransformationExecutor` against a `TransformationRegistry`. It offers two
execution strategies — `ELEMENT_BY_ELEMENT` (default) and `RULE_BY_RULE` (the
ETL-compatible order, so a migrated ETL script keeps behaving) — resolves
already-transformed targets through `ElementResolutionCache`, records source→target
links in `TransformationTrace`, and defers EMF containment writes through the
`deferred/` operation queue so parallel rule bodies stay safe.

**Who consumes it.** The `judo-tatami*` transformation repositories run their
Zeta route through these executors (`judo-tatami-core` carries the
`ETL` / `ZETA` / `BOTH` mode switch; `judo-tatami-jsl`'s `Jsl2PsmZetaTransformation`
and `Jsl2UiZetaTransformation` are the Zeta-side entry points), and the
`models/judo-meta-*` repositories run their Java validation rules through
`ValidationExecutor`. This module is therefore load-bearing for both layers and
changes here ripple estate-wide.

**Repo:** BlackBeltTechnology/judo-zeta | **License:** EPL-2.0 | **Java:** 21 |
**Build:** Maven 3.9.4+ (wrapper: `./mvnw`)

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, active
whenever `skipModules` is not `true`; `-DskipModules=true` builds the parent
alone. Declared order is build order — `zeta-common` and `zeta-annotations` come
first because both engines depend on them.

| Module | Artifact / packaging | What it contributes |
|---|---|---|
| `zeta-common` | `hu.blackbelt.judo.zeta.common`, `bundle` (OSGi) | The metamodel-neutral seam both engines share: `ModelProvider` (the interface each metamodel implements to expose traversal and naming), `ExtensionMethodRegistry` + `ExtensionMethodDescriptor` (helper methods callable from rule bodies), and `CacheKey` / `CacheKeyBuilder` backing `@Cached`. Deliberately dependency-light so nothing forces a metamodel dependency onto the engines. |
| `zeta-annotations` | `hu.blackbelt.judo.zeta.annotations`, `bundle` (OSGi) | The declarative vocabulary, and nothing else — 22 annotation types covering validation (`@ValidationContext`, `@Constraint`, `@Critique`, `@Satisfies`, `@Cached`), transformation (`@TransformationContext`, `@TransformRule`, `@Transform`/`@Transforms`, `@To`/`@Tos`, `@Lazy`, `@Abstract`, `@Primary`, `@Greedy`, `@ActivityBased`, `@Extends`, `@Detached`), the shared `@Guard` and `@ExtensionMethod`, and the `@PreExecution`/`@PostExecution` lifecycle hooks. Split out so a rule-authoring module compiles against the vocabulary without pulling in an engine. |
| `validation-core` | `hu.blackbelt.judo.zeta.validation-core`, `bundle` (OSGi) | The validation engine: `ValidationRegistry` discovers and orders annotated rules (walking superclasses and interfaces), `ValidationExecutor` runs them — sequentially, or on a work-stealing `ForkJoinPool` once the element count reaches 5000 — and `ValidationContext`, `ValidationResult`, `Severity`, `ValidationRule`, `ValidatorDescriptor`, `ValidationRuleBuilder` and `Guard` form the surface a metamodel binds to. `EolStyleCollections` keeps EVL-shaped collection idioms working so migrated rules read the same. |
| `transformation-core` | `hu.blackbelt.judo.zeta.transformation-core`, `bundle` (OSGi) | The transformation engine: `TransformationExecutor` + `TransformationRegistry` + `TransformationContext` drive `TransformRuleDescriptor` / `TransformDefinition` / `ToDefinition` rule metadata, with `RuleInheritanceGraph` resolving `@Extends`, `DiscriminatorResolver` and `EquivalentDiscriminatedStrategy` picking among candidate rules, `ActivationTracker` and `OriginalTracker` tracking what already fired, `ElementResolutionCache` answering "what did this source become", `TransformationTrace` recording it, and `TransformationMetrics` / `TransformationResult` / `TransformationException` reporting the run. The `deferred/` package (`OperationQueue`, `EMFOperation`, `DeferredEObject`, `DeferredEList`, `ContainmentOp`, `ContainmentDeferringProxy`) queues EMF containment writes so parallel creation stays thread-safe. |
| `p2` | `hu.blackbelt.judo.zeta.p2`, `jar` | Eclipse P2 update site packaging. `category.xml` groups the bundles into installable features (`hu.blackbelt.judo.zeta.common.feature` and siblings, each with a `.source` twin) and `src/assembly/assembly.xml` drives `maven-assembly-plugin` to produce the site archive — the delivery shape for IDE/Eclipse-side consumers. No engine code. |
| `osgi-itest` | `hu.blackbelt.judo.zeta.osgi.itest`, `jar` | The check the unit tests structurally cannot make: `ZetaLoadITest` boots a real Apache Karaf container through Pax Exam (features supplied by `KarafFeatureProvider`, container config under `src/test/resources/etc/`) and asserts the bundles resolve, activate and register their services there. |

## Repository layout

```
judo-zeta/
├── zeta-common/              # ModelProvider seam, extension-method + cache-key support
├── zeta-annotations/         # The annotation vocabulary (both frameworks)
├── validation-core/          # Core validation framework (OSGi bundle)
├── transformation-core/      # Core transformation framework
├── p2/                       # Eclipse P2 update site packaging
├── osgi-itest/               # Pax Exam integration tests
├── agent-docs/               # Detailed docs for coding agents (READ THESE)
├── .github/                  # CI/CD workflows
└── .mvn/                     # Maven wrapper config
```

The root `pom.xml` is the parent POM carrying the module list, dependency
management and every profile below; `validation-core/pom.xml` and
`transformation-core/pom.xml` carry the OSGi bundle configuration for the two
engines; `.mvn/jvm.config` supplies JVM args (memory, `--add-opens`),
`.mvn/extensions.xml` the Maven extensions, and `.github/workflows/build.yml`
the CI pipeline.

## Detailed documentation (agent-docs/)

**Start with `agent-docs/INDEX.md`** — it has a decision tree for which file to read.
Per-file detail for that directory lives in `agent-docs/AGENTS.md`, not here; the
reading order is:

- **`QUICK-REF.md` first** — it covers ~90% of transformation tasks on its own.
- **Writing rules:** `ANNOTATIONS.md` for the annotation vocabulary, `CONTEXT-API.md`
  for the `TransformationContext` method surface, `PATTERNS.md` for the harder shapes
  (inheritance, multi-source, lazy resolution, thread-safety).
- **Runtime semantics:** `EXECUTION.md` for execution flow, parallel mode, staging and
  deferred writes; `GUARD_CACHE.md` for `@Guard` evaluation and `@Cached` memoisation.
- **Porting off Epsilon:** `MIGRATION.md` (ETL → Zeta transformations) and
  `MIGRATION-EVL.md` (EVL → Zeta validations).
- **When it misbehaves:** `TROUBLESHOOTING.md`.

## Validation framework summary

**Annotations:** `@ValidationContext`, `@Constraint` (error), `@Critique` (warning), `@Guard`, `@Satisfies` (dependencies), `@Cached`, `@ExtensionMethod`, `@PreValidation`/`@PostValidation`

**Engine:** `ValidationExecutor` auto-parallelizes when elements ≥ 5000 (configurable), chunk size 100, ForkJoinPool with work-stealing.

**Key classes:** `ValidationRegistry`, `ValidationExecutor`, `ValidationContext`, `ValidationResult`, `ValidationRule` (functional interface)

→ See `agent-docs/MIGRATION-EVL.md` for validation patterns and examples.

## Transformation framework summary

**Annotations:** `@TransformationContext`, `@TransformRule`, `@Transform`/`@To`, `@Lazy`, `@Abstract`, `@Primary`, `@Greedy`, `@ActivityBased`, `@Extends`, `@Guard`, `@Detached`, `@PreExecution`/`@PostExecution`

**Execution strategies:** `ELEMENT_BY_ELEMENT` (default) vs `RULE_BY_RULE` (ETL-compatible)

**Key classes:** `TransformationExecutor`, `TransformationContext`, `TransformationRegistry`, `ElementResolutionCache`, `TransformationTrace`, `ExecutionStrategy`

**Thread-safety:** Two-phase staging (parallel create → sequential commit). Safe: `ctx.createTarget()`, `ctx.equivalent()`, reading source. Unsafe: modifying source, modifying other rules' targets, shared mutable state.

→ See `agent-docs/QUICK-REF.md` for transformation patterns and examples.

## Build commands

```bash
./mvnw clean install              # Full build with tests
./mvnw clean install -DskipTests  # Skip tests
./mvnw clean verify               # Build with code coverage
./mvnw test                       # Unit tests only
./mvnw verify -Dit.test=*ITest    # Integration tests only
```

**Maven profiles:** `modules` (supplies the six-module list; active unless `-DskipModules=true`), `release-judong` (internal Nexus), `release-central` (Maven Central), `sign-artifacts` (GPG), `release-dummy` (test to /tmp), `generate-github-asciidoc-diagrams` (documentation diagrams), `update-source-code-license` (license headers)

**Deploy:** `./mvnw clean deploy -Prelease-judong`

## Testing

**Unit tests:** Standard JUnit 5 in each module's `src/test/`.

**OSGi integration tests:** `osgi-itest/` uses Pax Exam + Karaf. Verifies bundle activation, service registration, EMF integration.

**Coverage:** JaCoCo reports at `target/site/jacoco/index.html` after `./mvnw clean verify`.

## Technology stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Target language |
| Maven | 3.9.4+ | Build system |
| Eclipse EMF | 2.38.0+ | Metamodel foundation |
| OSGi | 7.0.0 | Modularity framework |
| SLF4J + Logback | 2.0.16 / 1.5.12 | Logging |
| Lombok | 1.18.48 | Annotation processing |
| JUnit Jupiter | 5.11.3 | Testing |
| Apache Karaf | 4.4.7 | OSGi runtime (integration tests) |
| Pax Exam | 4.13.5 | OSGi integration testing |

## Git & versioning

- **Branches:** `develop` (main), `master` (stable), `feature/*`, `hotfix/*`, `release/*`, `increment/*`
- **Commits:** Conventional commits — `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`
- **Versioning:** `1.0.0-SNAPSHOT` (dev), `1.0.0.{timestamp}_{hash}_{branch}` (CI), `1.0.0` (release)

## Coding principles

1. Read the codebase before making changes. Never speculate about code you haven't opened.
2. Check in before major changes — verify the plan first.
3. Give high-level explanations of what you changed at each step.
4. Keep changes simple and minimal. Every change should impact as little code as possible.
5. Maintain architecture documentation.
6. Use clear variable names, Java naming conventions, Javadoc on public APIs.
7. Write modular, reusable code — smaller is better.

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 18 modules whose published result changes get the next major version. The 20 script-only modules and `judo-meta-jsl` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D11 Branch versions.** The local build uses the snapshots of the other modules, but CI uses the versions in `pom.xml`. After each group of ranks, the `<name>-version` properties of the next modules are set to the versions published from this branch (`..._feature_JNG_6548_Karaf45Jakarta`). Otherwise their CI runs with the old `develop` versions and fails. The release after the merge replaces them.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.

