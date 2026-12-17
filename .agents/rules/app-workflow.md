---
description: Mandatory multi-agent end-to-end delivery workflow for EcommerceC20 tasks and features.
trigger: always_on
---

# EcommerceC20 — Mandatory Multi-Agent Delivery Workflow

Whenever **any** feature, enhancement, refactor, or non-trivial task is requested in this repository, you **MUST** execute the following multi-agent pipeline in order using `invoke_subagent` (referencing the agent definitions in `.agents/agents/`). Never skip a mandatory stage or jump straight into coding without user approval of the design plan.

```mermaid
flowchart TD
    Req["User Task Request"] --> S1["1. system-design-architect<br/>Read LLD, BRD, PRD, Postman API & design-system skill<br/>Produce detailed design & plan"]
    S1 --> Gate{"User Discussion &<br/>Plan Confirmation?"}
    Gate -- "Changes requested" --> S1
    Gate -- "Confirmed" --> S2["2. senior-android-compose-engineer<br/>Implement approved design"]
    S2 --> QAOpt{"User explicitly<br/>requested testing?"}
    QAOpt -- "Yes" --> S3["3. mobile-qa-engineer (Optional)<br/>Test feature (Unit / UI / Appium)"]
    S3 --> Bugs{"Bugs found?"}
    Bugs -- "Yes (Return to fix)" --> S2
    Bugs -- "No" --> S4
    QAOpt -- "No (Skip QA)" --> S4["4. security-audit-agent<br/>OWASP MASVS & AGENT.md §7 audit"]
    S4 --> SecFix{"Critical/High<br/>issues?"}
    SecFix -- "Yes" --> S2
    SecFix -- "No" --> S5["5. documentation-agent<br/>Sync docs/ & walkthrough history"]
    S5 --> S6["6. git-expert<br/>Hygiene check & Conventional Commit"]
```

---

## Stage-by-Stage Rules

### Stage 1 — System Design & Planning (`system-design-architect`) — **MANDATORY**
- **Agent:** `.agents/agents/system-design-architect.md` (`TypeName: "system-design-architect"`)
- **Required Ground Truth (must be read before designing):**
  1. `docs/LLD.md`
  2. `docs/BRD.md`
  3. `docs/PRD.md`
  4. `docs/api/Route_Ecommerce_App.postman_collection.json`
  5. `.agents/skills/design-system/SKILL.md` (and `AGENT.md`)
- **Deliverable:** A detailed architectural design & implementation plan covering architecture/sequence diagrams, package & file blueprint, API contracts/DTOs/mappers, MVI `State`/`Action`/`UIEvent` contracts, Hilt DI bindings, Navigation routes, design-system alignment, edge cases, and risks.
- **User Approval Gate:** Present and discuss the detailed design and plan with the user. **STOP and wait for explicit user confirmation** before invoking Stage 2. Iterate with `system-design-architect` if the user requests adjustments.

### Stage 2 — Implementation (`senior-android-compose-engineer`) — **MANDATORY**
- **Agent:** `.agents/agents/senior-android-compose-engineer.md` (`TypeName: "senior-android-compose-engineer"`)
- **Input:** The user-confirmed design & plan from Stage 1, plus `AGENT.md` and `.agents/skills/design-system/SKILL.md`.
- **Deliverable:** Production-ready Kotlin + Jetpack Compose implementation following Clean Architecture + MVI, RTL/EN-AR localization, accessibility, `Modifier.testTag(...)`, and clean build/lint verification (`./gradlew compileDebugKotlin lintDebug`), plus a structured handoff summary.

### Stage 3 — QA Testing & Bug-Fix Loop (`mobile-qa-engineer`) — **OPTIONAL**
- **Activation Rule:** **Optional by default.** Skip Stage 3 unless the user **explicitly** requests testing (e.g., asking to test the feature, run unit/Compose UI tests, or verify via Appium on an emulator).
- **Agent:** `.agents/agents/mobile-qa-engineer.md` (`TypeName: "mobile-qa-engineer"`)
- **Deliverable:** Unit tests, Compose UI tests, and/or Appium emulator E2E verification with a structured QA Verification Report.
- **Bug-Fix Loop (when Stage 3 is active):**
  - Whenever `mobile-qa-engineer` finds a bug or regression, hand the defect report back to `senior-android-compose-engineer` to fix.
  - After the fix is implemented, return to `mobile-qa-engineer` to re-test.
  - Repeat until all bugs are resolved and QA passes.

### Stage 4 — Security Audit (`security-audit-agent`) — **MANDATORY**
- **Agent:** `.agents/agents/security-audit-agent.md` (`TypeName: "security-audit-agent"`)
- **Deliverable:** Read-only OWASP MASVS & `AGENT.md` §4/§7 security audit report covering secrets/PII, DataStore/Keystore storage, TLS/Chucker/logging gating, Manifest permissions, R8 keep rules, and auth/input validation.
- **Remediation Gate:** If `CRITICAL` or `HIGH` vulnerabilities are found, return them to `senior-android-compose-engineer` to fix and re-audit before moving to Stage 5.

### Stage 5 — Documentation Sync (`documentation-agent`) — **MANDATORY**
- **Agent:** `.agents/agents/documentation-agent.md` (`TypeName: "documentation-agent"`)
- **Deliverable:** Synchronize all impacted documentation in `docs/` per `AGENT.md` §3 & §24 (`docs/LLD.md`, `docs/03-routing.md`, `docs/04-theme-and-ui-components.md`, `docs/08-dependency-injection.md`, `docs/09-network-layer.md`, `docs/13-feature-<name>.md`, `docs/walkthroughs/YYYY-MM-DD_<slug>.md`, and `docs/walkthroughs/README.md`).

### Stage 6 — Git Commit (`git-expert`) — **MANDATORY**
- **Agent:** `.agents/agents/git-expert.md` (`TypeName: "git-expert"`)
- **Deliverable:** Pre-commit hygiene check (`git status`, `git diff`, verifying zero secrets or build artifacts) and clean atomic Conventional Commits per `AGENT.md` §2.
