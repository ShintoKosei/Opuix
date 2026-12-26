# Security Policy

## Supported Versions

Security updates are provided for the latest minor release of **Opuix**:

| Version | Supported |
| :--- | :---: |
| `0.1.x` | Yes |
| `< 0.1.0` | No |

## Reporting a Vulnerability

Please **do not** report security vulnerabilities through public GitHub issues, discussions, or pull requests.

Instead, submit a private report via GitHub Private Vulnerability Reporting:

- **GitHub Security Advisories**: <https://github.com/ShintoKosei/Opuix/security/advisories/new>

Please include:
- A clear description of the vulnerability and affected module/platform (`:opuix`, `:gallery`, `:androidApp`, Desktop, WebAssembly, or CI/build tooling).
- Minimal reproduction steps or proof-of-concept details.
- Potential impact and any suggested remediation.

## Response Expectations

- **Initial acknowledgement**: within **72 hours** of submission.
- **Triage & remediation plan**: within **7 days** for confirmed vulnerabilities, with coordinated disclosure once a patched release is published.

## Supply-Chain Security Controls

Opuix applies defense-in-depth controls across source, builds, and published releases:

- **Signed Commits & Tags**: Release commits and version tags (`v*`) are GPG-signed.
- **SLSA Build Provenance**: GitHub Release artifacts are attested via `actions/attest-build-provenance`.
- **Integrity Verification**: Every GitHub Release publishes `SHA256SUMS.txt`, Android release APKs are verified with `apksigner`, and pinned cross-packaging toolchains are verified by SHA-256 checksum.
- **Minimal Dependency Surface**: `:opuix` builds purely on Compose Foundation with zero transitive `androidx.compose.material` or analytics/tracking SDKs, and release workflows enforce least-privilege `GITHUB_TOKEN` permissions.
