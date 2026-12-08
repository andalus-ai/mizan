# JDK Policy

## Target strategy

JDK 28 is the primary development target for the initial Mizan implementation. The minimum supported JDK and release compatibility policy must be explicitly selected and tested before publishing implementation artifacts.

The repository must not claim compatibility with JDK releases that have not been tested.

## Feature adoption

Adopt Java and JVM capabilities when they improve correctness, clarity, maintainability, or measured performance.

| Capability | Likely application | Policy |
|---|---|---|
| Records | Immutable mathematical values and metadata | Use where appropriate |
| Sealed interfaces | Controlled expression and type families | Use where appropriate |
| Pattern matching | Expression traversal and structural processing | Use where it improves clarity |
| Valhalla value objects | Compact value-semantic identifiers and high-volume values | Evaluate when supported by the selected toolchain |
| Vector API | Numerical kernels and bulk computation | Primarily belongs in Aljabr |
| FFM API | Native integrations | Optional, only with demonstrated need |
| Modern concurrency APIs | Process and provider orchestration | Evaluate per workload |

## Preview features

Do not make public APIs unnecessarily dependent on preview features. If a preview feature is used internally, document the required JDK flags and compatibility implications, and keep the use isolated.

Always verify feature status and syntax against the actual JDK build used in CI. Do not assume a feature is final based only on a roadmap or anticipated release.

## Performance

Benchmark before specializing. Measure allocation rate, memory footprint, throughput, latency, startup cost, and end-to-end application impact. Math IR representation and numerical execution have different performance profiles; numerical vectorization belongs in computation providers rather than the semantic IR.
