# Security Posture

Scope: this repository is an academic artifact. The goal is baseline supply-chain hygiene and disciplined dependency handling suitable for a public portfolio repo.

Controls in place
1. Dependabot updates for Maven dependencies and GitHub Actions (.github/dependabot.yml)
2. The build workflow requests contents write access. The badge commit runs on main.
3. Maven dependency versions are declared in pom.xml. GitHub Actions are referenced by version tags.

Optional hardening (enable when the repository is public, or when GitHub Advanced Security is available)
1. Code scanning (CodeQL) for Java
2. Dependency review for pull requests
3. OWASP Dependency-Check in a scheduled workflow to avoid slowing the primary build
