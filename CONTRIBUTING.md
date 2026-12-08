# Contributing to Mizan

Thank you for helping build Mizan.

## Before making changes

1. Read the repository AGENTS.md.
2. Read the relevant architecture and design documents under docs/.
3. Identify the module that owns the capability.
4. Check whether an existing contract or implementation can be reused.
5. Keep the proposed change focused and explain its architectural impact.

## Development expectations

- Use the repository's configured JDK and Gradle toolchain.
- Prefer small, cohesive changes over broad speculative refactors.
- Keep core mathematical contracts independent of optional providers.
- Preserve exactness, assumptions, domains, and provenance.
- Add tests appropriate to the behavior being introduced.
- Update documentation and ADRs when a change affects architecture or public contracts.
- Do not claim tests, benchmarks, or external verification succeeded unless they were run.

## Pull requests

A useful pull request should describe:
- The problem and motivation.
- The owning module and responsibility.
- The design and alternatives considered when relevant.
- Compatibility and dependency impacts.
- Tests and validation actually performed.
- Documentation changes.

Keep unrelated formatting or refactoring out of focused changes.
