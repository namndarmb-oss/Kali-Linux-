# Dependency Security and SBOM
Date: 2026-12-20

## What was added
- CI workflow `.github/workflows/security-audit.yml`.
- `npm audit --audit-level=high` as a dependency vulnerability gate.
- CycloneDX-format SBOM generation using `npm sbom`.
- Web CI now runs automated tests before the production build.

## Important interpretation
The repository does not include a verified `package-lock.json` at this stage. CI creates a lockfile at run time and installs from it. For reproducible releases, the generated and reviewed lockfile should be committed after maintainers verify it. Until then, dependency resolution can change between runs.

No live registry query was executed in this environment. Therefore this report does not claim that the current dependency tree has zero vulnerabilities. The workflow must run in GitHub Actions to obtain current advisory results and an actual SBOM.

## Review notes
- `npm audit` checks advisories known to the configured npm registry; it is not a full code audit.
- An SBOM lists components and versions; it does not prove they are safe.
- Transitive dependencies must be included in the generated SBOM and reviewed.
- Avoid adding runtime dependencies without a documented need.
- Pin and review versions before a production release; do not blindly apply major-version upgrades.
- Store CI reports as artifacts and review every high/critical finding before release.

## Release gate
Do not publish a production wallet build while:
- the dependency audit fails at high or critical severity;
- the SBOM is missing;
- the dependency lockfile is absent/unreviewed;
- tests or build fail;
- an unresolved critical/high security finding affects wallet key handling, address derivation, signing, or transaction parsing.
